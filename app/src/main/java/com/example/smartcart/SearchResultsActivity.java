package com.example.smartcart;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcart.api.ApiClient;
import com.example.smartcart.api.OpenFoodFactsApi;
import com.example.smartcart.api.Product;
import com.example.smartcart.api.SearchResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Hasil pencarian produk (Open Food Facts) + chip kategori + empty state seperti di desain. */
public class SearchResultsActivity extends AppCompatActivity {

    public static final String EXTRA_QUERY = "query";

    private static final String[] CATEGORIES = {"All", "Drinks", "Snacks", "Dairy", "Fruits"};
    /** Kata yang dicari di categories_tags produk; null = semua. */
    private static final String[] CATEGORY_KEYS = {null, "beverages", "snacks", "dairies", "fruits"};

    private EditText etSearch;
    private ProgressBar progress;
    private TextView tvCount, tvEmptyTitle, tvEmptyBody, btnReset;
    private View emptyState;
    private LinearLayout chipRow;
    private ProductAdapter adapter;

    private Call<SearchResponse> call;
    private final List<Product> allProducts = new ArrayList<>();
    private int category = 0;
    private boolean errorMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        etSearch = findViewById(R.id.etSearch);
        progress = findViewById(R.id.progress);
        tvCount = findViewById(R.id.tvCount);
        emptyState = findViewById(R.id.emptyState);
        tvEmptyTitle = findViewById(R.id.emptyStateTitle);
        tvEmptyBody = findViewById(R.id.emptyStateBody);
        btnReset = findViewById(R.id.btnReset);
        chipRow = findViewById(R.id.chipRow);

        String query = getIntent().getStringExtra(EXTRA_QUERY);
        etSearch.setText(query == null ? "" : query);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            etSearch.setText("");
            etSearch.requestFocus();
        });
        findViewById(R.id.btnScanEmpty).setOnClickListener(v -> BarcodeScanner.start(this));
        btnReset.setOnClickListener(v -> {
            if (errorMode) {
                search();
            } else {
                category = 0;
                buildChips();
                applyFilter();
            }
        });
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String q = etSearch.getText().toString().trim();
                if (q.matches("\\d{8,14}")) {
                    BarcodeScanner.openProduct(this, q, "scanned");
                } else if (!q.isEmpty()) {
                    search();
                }
                return true;
            }
            return false;
        });

        adapter = new ProductAdapter(R.layout.item_product, product ->
                BarcodeScanner.openProduct(this, product.code, "viewed"));
        RecyclerView rv = findViewById(R.id.rvResults);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        buildChips();
        search();
    }

    private void buildChips() {
        Chips.build(chipRow, CATEGORIES, category, index -> {
            category = index;
            applyFilter();
        });
    }

    private void search() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) return;
        if (call != null) call.cancel();

        errorMode = false;
        progress.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);
        tvCount.setText("");
        adapter.setItems(null);
        allProducts.clear();

        call = ApiClient.get().search(query, OpenFoodFactsApi.FIELDS, 1, "process", 1, 30);
        call.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> c, Response<SearchResponse> r) {
                progress.setVisibility(View.GONE);
                if (!r.isSuccessful() || r.body() == null) {
                    showError("Server error (" + r.code() + "). Please try again.");
                    return;
                }
                // Buang produk tanpa barcode atau tanpa nama
                if (r.body().products != null) {
                    for (Product p : r.body().products) {
                        if (p.code != null && p.productName != null && !p.productName.trim().isEmpty()) {
                            allProducts.add(p);
                        }
                    }
                }
                applyFilter();
            }

            @Override
            public void onFailure(Call<SearchResponse> c, Throwable t) {
                if (c.isCanceled()) return;
                progress.setVisibility(View.GONE);
                showError("No connection. Check your internet and try again.");
            }
        });
    }

    /** Menyaring hasil API berdasarkan chip kategori. */
    private void applyFilter() {
        String key = CATEGORY_KEYS[category];
        List<Product> shown = new ArrayList<>();
        for (Product p : allProducts) {
            if (key == null || hasCategory(p, key)) shown.add(p);
        }
        adapter.setItems(shown);
        tvCount.setText(shown.size() + (shown.size() == 1 ? " product found" : " products found"));

        if (shown.isEmpty()) {
            tvEmptyTitle.setText("No products found");
            tvEmptyBody.setText("Try another keyword, scan the barcode directly, or add the item manually to your list.");
            btnReset.setText("Reset");
            btnReset.setVisibility(category != 0 ? View.VISIBLE : View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
        }
    }

    private boolean hasCategory(Product p, String key) {
        if (p.categoriesTags == null) return false;
        for (String tag : p.categoriesTags) {
            if (tag.contains(key)) return true;
        }
        return false;
    }

    private void showError(String message) {
        errorMode = true;
        adapter.setItems(null);
        tvCount.setText("");
        tvEmptyTitle.setText("Something went wrong");
        tvEmptyBody.setText(message);
        btnReset.setText("Try again");
        btnReset.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (call != null) call.cancel();
    }
}

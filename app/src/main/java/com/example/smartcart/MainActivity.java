package com.example.smartcart;

import android.content.Intent;
import android.content.SharedPreferences;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcart.api.ApiClient;
import com.example.smartcart.api.OpenFoodFactsApi;
import com.example.smartcart.api.Product;
import com.example.smartcart.api.SearchResponse;
import com.example.smartcart.db.AppDatabase;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Home: sapaan, search + scan, kategori, Popular Products (API), Recently Viewed (database). */
public class MainActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {"All", "Snacks", "Drinks", "Dairy", "Fruits", "Others"};
    /** Kata kunci pencarian Open Food Facts untuk tiap chip. */
    public static final String[] TERMS = {"oat", "granola", "juice", "milk", "apple", "olive oil"};
    private int category = 0;
    private Call<SearchResponse> popularCall;

    private int loadToken = 0;               // untuk mengabaikan hasil request yang sudah usang
    private List<Product> mixCache;          // hasil campuran All, supaya tidak memanggil server lagi

    private EditText etSearch;
    private ProgressBar progressPopular;
    private TextView tvPopularMsg, tvRecentEmpty;
    private ProductAdapter popularAdapter;
    private HistoryAdapter recentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        etSearch = findViewById(R.id.etSearch);
        progressPopular = findViewById(R.id.progressPopular);
        tvPopularMsg = findViewById(R.id.tvPopularMsg);
        tvRecentEmpty = findViewById(R.id.tvRecentEmpty);

        setupHeader();
        setupSearchAndScan();
        setupCategories();
        setupPopular();
        setupRecent();

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        BottomNav.setup(this, BottomNav.HOME);
    }

    private void setupHeader() {
        SharedPreferences prefs = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE);
        String name = prefs.getString("user_name", "");
        ((TextView) findViewById(R.id.tvHello)).setText(
                "Hello, " + (name.isEmpty() ? "Shopper" : name.split(" ")[0]) + "!");
    }

    private void setupSearchAndScan() {
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) runSearch(query);
                return true;
            }
            return false;
        });
        findViewById(R.id.btnScan).setOnClickListener(v -> BarcodeScanner.start(this));
        findViewById(R.id.tvSeeAll).setOnClickListener(v -> runSearch(TERMS[category]));
        findViewById(R.id.tvHistoryLink).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void runSearch(String query) {
        if (query.matches("\\d{8,14}")) {
            // Yang diketik adalah barcode -> langsung buka detail produk
            BarcodeScanner.openProduct(this, query, "scanned");
        } else {
            Intent i = new Intent(this, SearchResultsActivity.class);
            i.putExtra(SearchResultsActivity.EXTRA_CATEGORY, CATEGORIES[category]);
            startActivity(i);
        }
    }

    // ---------- Kategori + Popular Products ----------

    private void setupCategories() {
        LinearLayout row = findViewById(R.id.chipRow);
        Chips.build(row, CATEGORIES, category, index -> {
            category = index;
            loadPopular();
        });
    }

    private void setupPopular() {
        popularAdapter = new ProductAdapter(R.layout.item_product_card, product ->
                BarcodeScanner.openProduct(this, product.code, "viewed"));
        RecyclerView rv = findViewById(R.id.rvPopular);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(popularAdapter);
        loadPopular();
    }

    private void loadPopular() {
        if (popularCall != null) popularCall.cancel();
        int token = ++loadToken;
        progressPopular.setVisibility(View.VISIBLE);
        tvPopularMsg.setVisibility(View.GONE);
        popularAdapter.setItems(null);

        if (category == 0) {
            if (mixCache != null) {
                progressPopular.setVisibility(View.GONE);
                popularAdapter.setItems(mixCache);
                return;
            }
            loadMix(0, new ArrayList<>(), token);
            return;
        }

        popularCall = ApiClient.get().search(TERMS[category], OpenFoodFactsApi.FIELDS, 1, "process", 1, 20);
        popularCall.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> c, Response<SearchResponse> r) {
                progressPopular.setVisibility(View.GONE);
                List<Product> top = new ArrayList<>();
                if (r.isSuccessful() && r.body() != null && r.body().products != null) {
                    for (Product p : r.body().products) {
                        boolean ok = p.code != null && p.productName != null && !p.productName.trim().isEmpty()
                                && p.thumbnail() != null;
                        if (ok) top.add(p);
                        if (top.size() == 4) break;
                    }
                }
                popularAdapter.setItems(top);
                if (top.isEmpty()) showPopularMessage("No products to show right now.");
            }

            @Override
            public void onFailure(Call<SearchResponse> c, Throwable t) {
                if (c.isCanceled()) return;
                progressPopular.setVisibility(View.GONE);
                showPopularMessage("Can't load products. Check your internet connection.");
            }
        });
    }

    /** Mengambil 1 produk teratas dari TERMS[1..4] satu per satu (tidak serentak, supaya server tidak kewalahan). */
    private void loadMix(int idx, List<Product> picks, int token) {
        if (token != loadToken) return;               // user sudah pindah chip
        if (idx >= 4) {
            finishMix(picks);
            return;
        }

        popularCall = ApiClient.get().search(TERMS[idx + 1], OpenFoodFactsApi.FIELDS, 1, "process", 1, 10);
        popularCall.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> c, Response<SearchResponse> r) {
                if (token != loadToken) return;
                if (r.isSuccessful() && r.body() != null && r.body().products != null) {
                    for (Product p : r.body().products) {
                        boolean ok = p.code != null && p.productName != null
                                && !p.productName.trim().isEmpty() && p.thumbnail() != null;
                        if (ok) {
                            picks.add(p);
                            popularAdapter.setItems(new ArrayList<>(picks)); // tampil bertahap
                            break;
                        }
                    }
                }
                loadMix(idx + 1, picks, token);
            }

            @Override
            public void onFailure(Call<SearchResponse> c, Throwable t) {
                if (c.isCanceled() || token != loadToken) return;
                loadMix(idx + 1, picks, token);        // lewati kategori yang gagal
            }
        });
    }

    private void finishMix(List<Product> picks) {
        progressPopular.setVisibility(View.GONE);
        popularAdapter.setItems(picks);
        if (picks.isEmpty()) {
            showPopularMessage("No products to show right now.");
        } else {
            mixCache = picks;
        }
    }

    private void showPopularMessage(String msg) {
        tvPopularMsg.setText(msg);
        tvPopularMsg.setVisibility(View.VISIBLE);
    }

    // ---------- Recently Viewed (dari tabel scan_history) ----------

    private void setupRecent() {
        recentAdapter = new HistoryAdapter(p -> BarcodeScanner.openProduct(this, p.barcode, "viewed"));
        RecyclerView rv = findViewById(R.id.rvRecent);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(recentAdapter);

        AppDatabase.get(this).scanHistoryDao().observeRecent(2).observe(this, list -> {
            recentAdapter.setItems(list);
            tvRecentEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (popularCall != null) popularCall.cancel();
    }
}
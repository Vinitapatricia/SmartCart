package com.example.smartcart;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.smartcart.api.ApiClient;
import com.example.smartcart.api.OpenFoodFactsApi;
import com.example.smartcart.api.Product;
import com.example.smartcart.api.ProductResponse;
import com.example.smartcart.db.AppDatabase;
import com.example.smartcart.db.ScannedProduct;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Detail produk sesuai desain: foto, Nutri-Score A-E, Nutritional Facts, Ingredients, tombol Add to My List. */
public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BARCODE = "barcode";
    public static final String EXTRA_SOURCE = "source";   // "scanned" atau "viewed"

    private String barcode, source;
    private Product product;
    private Call<ProductResponse> call;

    private View progress, content, errorBox, ctaBar;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        barcode = getIntent().getStringExtra(EXTRA_BARCODE);
        source = "scanned".equals(getIntent().getStringExtra(EXTRA_SOURCE)) ? "scanned" : "viewed";

        progress = findViewById(R.id.progress);
        content = findViewById(R.id.content);
        errorBox = findViewById(R.id.errorBox);
        ctaBar = findViewById(R.id.ctaBar);
        tvError = findViewById(R.id.tvError);

        ((TextView) findViewById(R.id.tvEan)).setText(barcode == null ? "" : "EAN " + barcode);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnRetry).setOnClickListener(v -> load());
        findViewById(R.id.btnAddToList).setOnClickListener(v -> {
            if (product != null) ListActions.addProduct(this, product);
        });

        load();
    }

    private void load() {
        if (barcode == null || barcode.isEmpty()) {
            showError("No barcode given.", false);
            return;
        }
        progress.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
        errorBox.setVisibility(View.GONE);
        ctaBar.setVisibility(View.GONE);

        call = ApiClient.get().getProduct(barcode, OpenFoodFactsApi.FIELDS);
        call.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> c, Response<ProductResponse> r) {
                // Open Food Facts membalas HTTP 404 kalau barcode tidak dikenal
                if (r.code() == 404 || (r.body() != null && r.body().status != 1)) {
                    showError("Product " + barcode + " was not found in Open Food Facts.", false);
                    return;
                }
                if (!r.isSuccessful() || r.body() == null || r.body().product == null) {
                    showError("Server error (" + r.code() + "). Please try again.", true);
                    return;
                }
                product = r.body().product;
                if (product.code == null) product.code = barcode;
                bind(product);
                saveToHistory(product);
            }

            @Override
            public void onFailure(Call<ProductResponse> c, Throwable t) {
                if (c.isCanceled()) return;
                showError("No connection. Check your internet and try again.", true);
            }
        });
    }

    private void showError(String message, boolean canRetry) {
        progress.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
        ctaBar.setVisibility(View.GONE);
        errorBox.setVisibility(View.VISIBLE);
        tvError.setText(message);
        findViewById(R.id.btnRetry).setVisibility(canRetry ? View.VISIBLE : View.GONE);
    }

    /** Simpan ke tabel scan_history (tampil di History dan Recently Viewed). */
    private void saveToHistory(Product p) {
        ScannedProduct s = new ScannedProduct();
        s.barcode = p.code;
        s.name = p.displayName();
        s.brand = p.displayBrand();
        s.imageUrl = p.thumbnail();
        s.nutriScore = p.grade();
        s.type = source;
        s.scannedAt = System.currentTimeMillis();
        AppDatabase db = AppDatabase.get(this);
        AppDatabase.io(() -> db.scanHistoryDao().insert(s));
    }

    // ---------- Tampilan ----------

    private void bind(Product p) {
        progress.setVisibility(View.GONE);
        errorBox.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
        ctaBar.setVisibility(View.VISIBLE);

        String img = p.imageUrl != null ? p.imageUrl : p.thumbnail();
        Glide.with(this).load(img).into((ImageView) findViewById(R.id.imgProduct));

        String brandLine = p.displayBrand();
        if (p.quantity != null && !p.quantity.isEmpty()) {
            brandLine = brandLine.isEmpty() ? p.quantity : brandLine + " · " + p.quantity;
        }
        TextView tvBrand = findViewById(R.id.tvBrand);
        tvBrand.setText(brandLine);
        tvBrand.setVisibility(brandLine.isEmpty() ? View.GONE : View.VISIBLE);
        ((TextView) findViewById(R.id.tvName)).setText(p.displayName());

        bindWarnings(p);
        bindNutriScore(p);
        bindNutrition(p);

        boolean hasIng = p.ingredientsText != null && !p.ingredientsText.trim().isEmpty();
        ((TextView) findViewById(R.id.tvIngredients)).setText(
                hasIng ? p.ingredientsText.trim() : "Ingredients not available.");
    }

    /** Kartu merah hanya muncul kalau produk bentrok dengan alergi/diet dari Preferences. */
    private void bindWarnings(Product p) {
        List<String> warnings = FilterChecker.check(this, p);
        View card = findViewById(R.id.cardWarning);
        if (warnings.isEmpty()) {
            card.setVisibility(View.GONE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String w : warnings) {
            if (sb.length() > 0) sb.append('\n');
            sb.append("• ").append(w);
        }
        ((TextView) findViewById(R.id.tvWarnings)).setText(sb.toString());
        card.setVisibility(View.VISIBLE);
    }

    /** Skala A-E: huruf produk lebih besar dengan garis tepi, sisanya pudar (seperti desain). */
    private void bindNutriScore(Product p) {
        String grade = p.grade();
        LinearLayout scale = findViewById(R.id.nutriScale);
        scale.removeAllViews();

        for (String g : NutriScore.GRADES) {
            boolean active = g.equals(grade);
            TextView t = new TextView(this);
            t.setText(g.toUpperCase());
            t.setGravity(Gravity.CENTER);
            t.setTextSize(active ? 16 : 11);
            t.setTypeface(t.getTypeface(), Typeface.BOLD);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(8));
            if (active) {
                bg.setColor(NutriScore.color(g));
                bg.setStroke(dp(2), Color.parseColor("#292D2A"));
                t.setTextColor(NutriScore.textColor(g));
            } else {
                bg.setColor(Color.argb(0x59, Color.red(NutriScore.color(g)),
                        Color.green(NutriScore.color(g)), Color.blue(NutriScore.color(g))));
                t.setTextColor(Color.parseColor("#292D2A"));
            }
            t.setBackground(bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    dp(active ? 32 : 24), dp(active ? 36 : 28));
            lp.setMargins(dp(2), 0, dp(2), 0);
            scale.addView(t, lp);
        }
        ((TextView) findViewById(R.id.tvNutriDesc)).setText(NutriScore.describe(grade));
    }

    private void bindNutrition(Product p) {
        LinearLayout rows = findViewById(R.id.nutritionRows);
        rows.removeAllViews();
        Product.Nutriments n = p.nutriments;
        if (n != null) {
            addRow(rows, "Energy", fmt(n.energyKcal, "kcal", 0), false);
            addRow(rows, "Fat", fmt(n.fat, "g", 1), false);
            addRow(rows, "Saturated fat", fmt(n.saturatedFat, "g", 1), true);
            addRow(rows, "Carbohydrates", fmt(n.carbs, "g", 1), false);
            addRow(rows, "Sugars", fmt(n.sugars, "g", 1), true);
            addRow(rows, "Protein", fmt(n.proteins, "g", 1), false);
            addRow(rows, "Salt", fmt(n.salt, "g", 2), false);
        }
        if (rows.getChildCount() == 0) {
            TextView none = new TextView(this);
            none.setText("No nutrition data available.");
            none.setTextSize(14);
            none.setTextColor(ContextCompat.getColor(this, R.color.sc_on_variant));
            rows.addView(none);
        }
    }

    private String fmt(Double v, String unit, int decimals) {
        if (v == null) return null;
        return String.format(Locale.US, "%." + decimals + "f %s", v, unit);
    }

    /** Satu baris tabel: label kiri, nilai kanan, garis pemisah tipis di bawahnya. */
    private void addRow(LinearLayout parent, String label, String value, boolean sub) {
        if (value == null) return;   // lewati nutrisi yang datanya kosong

        if (parent.getChildCount() > 0) {
            View line = new View(this);
            line.setBackgroundColor(ContextCompat.getColor(this, R.color.sc_outline_variant_40));
            parent.addView(line, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(sub ? dp(12) : 0, dp(8), 0, dp(8));

        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(sub ? 12 : 14);
        l.setTextColor(ContextCompat.getColor(this, sub ? R.color.sc_on_variant : R.color.dark_charcoal));
        row.addView(l, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(sub ? 12 : 14);
        v.setTextColor(ContextCompat.getColor(this, sub ? R.color.sc_on_variant : R.color.dark_charcoal));
        if (!sub) v.setTypeface(v.getTypeface(), Typeface.BOLD);
        row.addView(v);

        parent.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private int dp(int value) {
        return NutriScore.dp(this, value);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (call != null) call.cancel();
    }
}

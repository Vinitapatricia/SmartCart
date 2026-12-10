package com.example.smartcart;

import android.view.View;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcart.db.AppDatabase;
import com.example.smartcart.db.ScannedProduct;

import java.util.ArrayList;
import java.util.List;

/** History: daftar produk yang pernah di-scan / dilihat, dengan filter All / Scanned / Viewed. */
public class HistoryActivity extends AppCompatActivity {

    private static final String[] FILTERS = {"all", "scanned", "viewed"};

    private HistoryAdapter adapter;
    private List<ScannedProduct> all = new ArrayList<>();
    private int filter = 0;
    private TextView[] segs;
    private View empty;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        empty = findViewById(R.id.emptyHistory);
        rv = findViewById(R.id.rvHistory);
        segs = new TextView[]{findViewById(R.id.segAll), findViewById(R.id.segScanned), findViewById(R.id.segViewed)};

        adapter = new HistoryAdapter(p -> BarcodeScanner.openProduct(this, p.barcode, "viewed"));
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        for (int i = 0; i < segs.length; i++) {
            final int index = i;
            segs[i].setOnClickListener(v -> {
                filter = index;
                render();
            });
        }

        AppDatabase db = AppDatabase.get(this);
        findViewById(R.id.btnClearAll).setOnClickListener(v ->
                AppDatabase.io(() -> db.scanHistoryDao().deleteAll()));
        findViewById(R.id.btnScanEmpty).setOnClickListener(v -> BarcodeScanner.start(this));

        db.scanHistoryDao().observeAll().observe(this, list -> {
            all = list == null ? new ArrayList<>() : list;
            render();
        });

        BottomNav.setup(this, BottomNav.HISTORY);
    }

    private void render() {
        for (int i = 0; i < segs.length; i++) {
            boolean active = i == filter;
            segs[i].setBackgroundResource(active ? R.drawable.bg_seg_on : 0);
            segs[i].setTextColor(ContextCompat.getColor(this,
                    active ? R.color.dark_charcoal : R.color.sc_on_variant));
        }
        List<ScannedProduct> shown = new ArrayList<>();
        for (ScannedProduct p : all) {
            if (filter == 0 || FILTERS[filter].equals(p.type)) shown.add(p);
        }
        adapter.setItems(shown);
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setVisibility(shown.isEmpty() ? View.GONE : View.VISIBLE);
    }
}

package com.example.smartcart;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartcart.db.AppDatabase;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

/** My List: daftar belanja dari database Room, progres belanja, tambah manual lewat bottom sheet. */
public class MyListActivity extends AppCompatActivity {

    private AppDatabase db;
    private ShoppingListAdapter adapter;
    private TextView tvProgressLabel, tvProgressPct;
    private LinearProgressIndicator progressBar;
    private View cardProgress, emptyList;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = AppDatabase.get(this);
        tvProgressLabel = findViewById(R.id.tvProgressLabel);
        tvProgressPct = findViewById(R.id.tvProgressPct);
        progressBar = findViewById(R.id.progressBar);
        cardProgress = findViewById(R.id.cardProgress);
        emptyList = findViewById(R.id.emptyList);
        rv = findViewById(R.id.rvList);

        adapter = new ShoppingListAdapter(new ShoppingListAdapter.Listener() {
            @Override
            public void onChecked(ShoppingItem item, boolean checked) {
                item.checked = checked;
                AppDatabase.io(() -> db.shoppingItemDao().update(item));
            }

            @Override
            public void onQuantity(ShoppingItem item, int newQuantity) {
                AppDatabase.io(() -> db.shoppingItemDao().setQuantity(item.id, newQuantity));
            }

            @Override
            public void onDelete(ShoppingItem item) {
                AppDatabase.io(() -> db.shoppingItemDao().delete(item));
            }

            @Override
            public void onOpen(ShoppingItem item) {
                BarcodeScanner.openProduct(MyListActivity.this, item.barcode, "viewed");
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // LiveData: setiap tabel berubah, daftar + progres ikut ter-update otomatis
        db.shoppingItemDao().observeAll().observe(this, this::render);

        findViewById(R.id.btnAddManual).setOnClickListener(v -> showAddSheet());
        findViewById(R.id.btnEmptyAdd).setOnClickListener(v -> showAddSheet());

        BottomNav.setup(this, BottomNav.LIST);
    }

    private void render(List<ShoppingItem> items) {
        adapter.submitList(items);
        int total = items.size();
        int done = 0;
        for (ShoppingItem it : items) if (it.isChecked()) done++;
        int pct = total == 0 ? 0 : Math.round(done * 100f / total);

        tvProgressLabel.setText(done + " of " + total + " items completed");
        tvProgressPct.setText(pct + "%");
        progressBar.setProgressCompat(pct, true);

        boolean isEmpty = total == 0;
        emptyList.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        cardProgress.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void showAddSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View v = getLayoutInflater().inflate(R.layout.dialog_add_item, null);
        sheet.setContentView(v);

        EditText etName = v.findViewById(R.id.etManualName);
        EditText etQty = v.findViewById(R.id.etManualQty);
        v.findViewById(R.id.btnCloseSheet).setOnClickListener(x -> sheet.dismiss());
        v.findViewById(R.id.btnSaveManual).setOnClickListener(x -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Enter a product name");
                return;
            }
            int qty = 1;
            try {
                qty = Math.max(1, Integer.parseInt(etQty.getText().toString().trim()));
            } catch (NumberFormatException ignored) { }

            ShoppingItem item = new ShoppingItem(name, false);
            item.quantity = qty;
            AppDatabase.io(() -> db.shoppingItemDao().insert(item));
            sheet.dismiss();
        });
        sheet.show();
        etName.requestFocus();
    }
}

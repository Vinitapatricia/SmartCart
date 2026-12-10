package com.example.smartcart;

import android.app.Activity;
import android.widget.Toast;

import com.example.smartcart.api.Product;
import com.example.smartcart.db.AppDatabase;

/** Aksi bersama: tambah produk dari hasil pencarian / detail ke daftar belanja. */
public final class ListActions {

    private ListActions() { }

    public static void addProduct(Activity activity, Product product) {
        AppDatabase db = AppDatabase.get(activity);
        AppDatabase.io(() -> {
            boolean exists = product.code != null
                    && db.shoppingItemDao().findByBarcode(product.code) != null;
            if (!exists) {
                db.shoppingItemDao().insert(ShoppingItem.fromProduct(product));
            }
            activity.runOnUiThread(() -> Toast.makeText(activity,
                    exists ? "Already in your list" : "Added to My List",
                    Toast.LENGTH_SHORT).show());
        });
    }
}

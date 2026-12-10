package com.example.smartcart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.example.smartcart.api.Product;

/**
 * Satu baris di tabel "shopping_items" (database SQLite lewat Room).
 * Item bisa diketik manual (hanya name) atau berasal dari produk Open Food Facts
 * (barcode, brand, imageUrl, nutriScore terisi).
 */
@Entity(tableName = "shopping_items")
public class ShoppingItem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    public boolean checked;

    public int quantity = 1;

    @Nullable public String barcode;
    @Nullable public String brand;
    @Nullable public String imageUrl;
    @Nullable public String nutriScore;   // "a".."e" atau null

    public long addedAt;

    /** Dipakai Room. */
    public ShoppingItem() { }

    @Ignore
    public ShoppingItem(@NonNull String name, boolean checked) {
        this.name = name;
        this.checked = checked;
        this.addedAt = System.currentTimeMillis();
    }

    /** Membuat item daftar belanja dari produk Open Food Facts. */
    public static ShoppingItem fromProduct(Product p) {
        ShoppingItem item = new ShoppingItem(p.displayName(), false);
        item.barcode = p.code;
        item.brand = p.displayBrand();
        item.imageUrl = p.thumbnail();
        item.nutriScore = p.grade();
        return item;
    }

    public String getName() { return name; }
    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; }
}

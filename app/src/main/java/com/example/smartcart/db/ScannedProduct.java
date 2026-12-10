package com.example.smartcart.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Riwayat produk yang pernah dilihat/di-scan (tabel "scan_history"). */
@Entity(tableName = "scan_history")
public class ScannedProduct {

    @PrimaryKey
    @NonNull
    public String barcode = "";

    @Nullable public String name;
    @Nullable public String brand;
    @Nullable public String imageUrl;
    @Nullable public String nutriScore;

    /** "scanned" (lewat scan/barcode) atau "viewed" (dibuka dari hasil pencarian / daftar). */
    @NonNull public String type = "viewed";

    public long scannedAt;
}

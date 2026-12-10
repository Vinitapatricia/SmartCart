package com.example.smartcart.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.smartcart.ShoppingItem;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Database SQLite aplikasi (file: smartcart.db).
 * Dua tabel: shopping_items (daftar belanja) dan scan_history (riwayat produk).
 */
@Database(entities = {ShoppingItem.class, ScannedProduct.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ShoppingItemDao shoppingItemDao();

    public abstract ScanHistoryDao scanHistoryDao();

    private static volatile AppDatabase instance;

    /** Insert/update/delete tidak boleh di main thread, jalankan lewat executor ini. */
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "smartcart.db")
                            .fallbackToDestructiveMigration() // versi 1 -> 2: data lama dibuang (masih tahap pengembangan)
                            .build();
                }
            }
        }
        return instance;
    }

    public static void io(Runnable task) {
        IO.execute(task);
    }
}

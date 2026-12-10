package com.example.smartcart.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ScanHistoryDao {

    /** REPLACE: kalau produk yang sama dilihat lagi, waktunya diperbarui. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ScannedProduct product);

    @Query("SELECT * FROM scan_history ORDER BY scannedAt DESC")
    LiveData<List<ScannedProduct>> observeAll();

    @Query("DELETE FROM scan_history")
    void deleteAll();

    @Query("SELECT * FROM scan_history ORDER BY scannedAt DESC LIMIT :limit")
    LiveData<List<ScannedProduct>> observeRecent(int limit);

    @Query("SELECT COUNT(*) FROM scan_history")
    LiveData<Integer> observeCount();
}

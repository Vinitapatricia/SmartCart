package com.example.smartcart.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.smartcart.ShoppingItem;

import java.util.List;

@Dao
public interface ShoppingItemDao {

    /** Item yang belum dicentang tampil di atas, yang sudah di bawah. */
    @Query("SELECT * FROM shopping_items ORDER BY addedAt DESC")
    LiveData<List<ShoppingItem>> observeAll();

    @Query("SELECT COUNT(*) FROM shopping_items")
    LiveData<Integer> observeCount();

    @Query("SELECT * FROM shopping_items WHERE barcode = :barcode LIMIT 1")
    ShoppingItem findByBarcode(String barcode);

    /** Dipakai tombol +/- jumlah. */
    @Query("UPDATE shopping_items SET quantity = :quantity WHERE id = :id")
    void setQuantity(long id, int quantity);

    @Insert
    long insert(ShoppingItem item);

    @Update
    void update(ShoppingItem item);

    @Delete
    void delete(ShoppingItem item);

    @Query("DELETE FROM shopping_items WHERE checked = 1")
    int deleteChecked();
}

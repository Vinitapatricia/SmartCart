package com.example.smartcart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartcart.api.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Daftar produk dari API. Dipakai dua kali dengan layout berbeda:
 * item_product (baris, halaman Search) dan item_product_card (grid, Popular Products di Home).
 * Kedua layout memakai id yang sama.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface Listener {
        void onOpen(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final int layoutRes;
    private final Listener listener;

    public ProductAdapter(@LayoutRes int layoutRes, Listener listener) {
        this.layoutRes = layoutRes;
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        h.name.setText(p.displayName());

        String sub = p.displayBrand();
        // Baris Search menampilkan "Brand · 1 L", kartu Home hanya brand
        if (layoutRes == R.layout.item_product && p.quantity != null && !p.quantity.isEmpty()) {
            sub = sub.isEmpty() ? p.quantity : sub + " · " + p.quantity;
        }
        h.brand.setText(sub);
        h.brand.setVisibility(sub.isEmpty() ? View.GONE : View.VISIBLE);

        Glide.with(h.image).load(p.thumbnail()).centerCrop().into(h.image);
        NutriScore.bindBadge(h.badge, p.grade());
        h.itemView.setOnClickListener(v -> listener.onOpen(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name, brand, badge;

        ViewHolder(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.imgProduct);
            name = v.findViewById(R.id.tvProductName);
            brand = v.findViewById(R.id.tvProductBrand);
            badge = v.findViewById(R.id.tvProductBadge);
        }
    }
}

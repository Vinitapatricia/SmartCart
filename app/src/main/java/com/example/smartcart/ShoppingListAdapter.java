package com.example.smartcart;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.Objects;

/** Kartu item di halaman My List: checkbox, foto, nama, stepper jumlah, hapus. */
public class ShoppingListAdapter extends ListAdapter<ShoppingItem, ShoppingListAdapter.ViewHolder> {

    public interface Listener {
        void onChecked(ShoppingItem item, boolean checked);
        void onQuantity(ShoppingItem item, int newQuantity);
        void onDelete(ShoppingItem item);
        void onOpen(ShoppingItem item);   // hanya untuk item yang punya barcode
    }

    private final Listener listener;

    public ShoppingListAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<ShoppingItem> DIFF = new DiffUtil.ItemCallback<ShoppingItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ShoppingItem a, @NonNull ShoppingItem b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ShoppingItem a, @NonNull ShoppingItem b) {
            return a.checked == b.checked && a.quantity == b.quantity && a.name.equals(b.name)
                    && Objects.equals(a.imageUrl, b.imageUrl);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ShoppingItem item = getItem(position);
        h.name.setText(item.getName());
        h.qty.setText(String.valueOf(item.quantity));

        Glide.with(h.image).clear(h.image);
        if (item.imageUrl != null && !item.imageUrl.isEmpty()) {
            h.image.setPadding(0, 0, 0, 0);
            Glide.with(h.image).load(item.imageUrl).centerCrop().into(h.image);
        } else {
            // Item manual: ikon keranjang sebagai pengganti foto
            int pad = NutriScore.dp(h.image.getContext(), 11);
            h.image.setPadding(pad, pad, pad, pad);
            h.image.setImageResource(R.drawable.ic_cart);
        }

        // Lepas listener lama dulu supaya baris yang di-recycle tidak memicu event sendiri
        h.checkBox.setOnCheckedChangeListener(null);
        h.checkBox.setChecked(item.isChecked());
        applyDoneStyle(h, item.isChecked());

        h.checkBox.setOnCheckedChangeListener((button, isChecked) -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onChecked(getItem(pos), isChecked);
        });
        h.minus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            ShoppingItem it = getItem(pos);
            if (it.quantity > 1) listener.onQuantity(it, it.quantity - 1);
        });
        h.plus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            ShoppingItem it = getItem(pos);
            listener.onQuantity(it, it.quantity + 1);
        });
        h.delete.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDelete(getItem(pos));
        });
        h.itemView.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            ShoppingItem clicked = getItem(pos);
            if (clicked.barcode != null) listener.onOpen(clicked);
        });
    }

    private void applyDoneStyle(ViewHolder h, boolean done) {
        int flags = h.name.getPaintFlags();
        if (done) {
            h.name.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
            h.name.setTextColor(ContextCompat.getColor(h.name.getContext(), R.color.sc_on_variant));
        } else {
            h.name.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.name.setTextColor(ContextCompat.getColor(h.name.getContext(), R.color.dark_charcoal));
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkBox;
        final ImageView image, delete;
        final TextView name, qty, minus, plus;

        ViewHolder(@NonNull View v) {
            super(v);
            checkBox = v.findViewById(R.id.cbItem);
            image = v.findViewById(R.id.imgItem);
            name = v.findViewById(R.id.tvItemName);
            qty = v.findViewById(R.id.tvQty);
            minus = v.findViewById(R.id.btnMinus);
            plus = v.findViewById(R.id.btnPlus);
            delete = v.findViewById(R.id.btnDeleteItem);
        }
    }
}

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
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ViewHolder> {

    /** Called whenever an item is ticked, unticked or removed, so the screen can save. */
    public interface OnListChangedListener {
        void onListChanged();
    }

    private final List<ShoppingItem> items;
    private final OnListChangedListener listener;

    public ShoppingListAdapter(List<ShoppingItem> items, OnListChangedListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);
        holder.name.setText(item.getName());

        // Remove the old listener first so recycled rows don't fire it by accident
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(item.isChecked());
        applyDoneStyle(holder, item.isChecked());

        holder.checkBox.setOnCheckedChangeListener((button, isChecked) -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            items.get(pos).setChecked(isChecked);
            applyDoneStyle(holder, isChecked);
            listener.onListChanged();
        });

        holder.delete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            items.remove(pos);
            notifyItemRemoved(pos);
            listener.onListChanged();
        });
    }

    private void applyDoneStyle(ViewHolder holder, boolean done) {
        int flags = holder.name.getPaintFlags();
        if (done) {
            holder.name.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.name.setTextColor(ContextCompat.getColor(holder.name.getContext(), R.color.sc_hint));
        } else {
            holder.name.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.name.setTextColor(ContextCompat.getColor(holder.name.getContext(), R.color.dark_charcoal));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkBox;
        final TextView name;
        final ImageView delete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.cbItem);
            name = itemView.findViewById(R.id.tvItemName);
            delete = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}

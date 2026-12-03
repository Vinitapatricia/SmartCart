package com.example.smartcart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectableAdapter extends RecyclerView.Adapter<SelectableAdapter.ViewHolder> {

    private final List<SelectableItem> items;
    private final int layoutRes;

    public SelectableAdapter(List<SelectableItem> items, @LayoutRes int layoutRes) {
        this.items = new ArrayList<>(items);
        this.layoutRes = layoutRes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SelectableItem item = items.get(position);
        holder.tv.setText(item.getName());
        holder.tv.setSelected(item.isSelected());

        if (item.getIconRes() != 0) {
            holder.tv.setCompoundDrawablesRelativeWithIntrinsicBounds(item.getIconRes(), 0, 0, 0);
        }

        holder.tv.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            SelectableItem clicked = items.get(pos);
            clicked.setSelected(!clicked.isSelected());
            holder.tv.setSelected(clicked.isSelected());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public Set<String> getSelectedNames() {
        Set<String> result = new HashSet<>();
        for (SelectableItem item : items) {
            if (item.isSelected()) result.add(item.getName());
        }
        return result;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tv;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tv = itemView.findViewById(R.id.tvItem);
        }
    }
}

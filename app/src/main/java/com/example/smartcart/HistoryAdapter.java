package com.example.smartcart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import android.content.res.ColorStateList;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartcart.db.ScannedProduct;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Baris riwayat produk (dipakai di History dan "Recently Viewed" di Home). */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    public interface Listener {
        void onOpen(ScannedProduct product);
    }

    private final List<ScannedProduct> items = new ArrayList<>();
    private final Listener listener;

    public HistoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ScannedProduct> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ScannedProduct p = items.get(position);
        boolean scanned = "scanned".equals(p.type);

        h.name.setText(p.name != null ? p.name : p.barcode);

        String when = (scanned ? "Scanned " : "Viewed ") + formatTime(p.scannedAt);
        h.sub.setText(p.brand == null || p.brand.isEmpty() ? when : p.brand + " · " + when);

        Glide.with(h.image).load(p.imageUrl).centerCrop().into(h.image);

        h.icon.setImageResource(scanned ? R.drawable.ic_scan : R.drawable.ic_visibility);
        ImageViewCompat.setImageTintList(h.icon, ColorStateList.valueOf(ContextCompat.getColor(
                h.icon.getContext(), scanned ? R.color.primary : R.color.sc_outline)));

        h.itemView.setOnClickListener(v -> listener.onOpen(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** "Today, 9:40 AM" / "Yesterday" / "Nov 25" seperti di desain. */
    static String formatTime(long millis) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(millis);
        Calendar now = Calendar.getInstance();

        boolean sameYear = then.get(Calendar.YEAR) == now.get(Calendar.YEAR);
        int diff = now.get(Calendar.DAY_OF_YEAR) - then.get(Calendar.DAY_OF_YEAR);
        if (sameYear && diff == 0) {
            return "Today, " + new SimpleDateFormat("h:mm a", Locale.US).format(new Date(millis));
        }
        if (sameYear && diff == 1) return "Yesterday";
        return new SimpleDateFormat("MMM d", Locale.US).format(new Date(millis));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image, icon;
        final TextView name, sub;

        ViewHolder(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.imgHistory);
            icon = v.findViewById(R.id.icHistoryType);
            name = v.findViewById(R.id.tvHistoryName);
            sub = v.findViewById(R.id.tvHistorySub);
        }
    }
}

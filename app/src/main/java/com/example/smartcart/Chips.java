package com.example.smartcart;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/** Chip kategori horizontal (All, Snacks, Drinks, ...) seperti di desain. */
public final class Chips {

    public interface OnSelect {
        void onSelect(int index);
    }

    private Chips() { }

    /** Menggambar ulang semua chip; chip ke-[selected] berwarna hijau penuh. */
    public static void build(LinearLayout row, String[] labels, int selected, OnSelect callback) {
        row.removeAllViews();
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            boolean active = i == selected;
            TextView chip = new TextView(row.getContext());
            chip.setText(labels[i]);
            chip.setTextSize(12);
            chip.setTypeface(chip.getTypeface(), android.graphics.Typeface.BOLD);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setPadding(NutriScore.dp(row.getContext(), 16), NutriScore.dp(row.getContext(), 8),
                    NutriScore.dp(row.getContext(), 16), NutriScore.dp(row.getContext(), 8));
            chip.setBackgroundResource(active ? R.drawable.bg_chip_filter_on : R.drawable.bg_chip_filter_off);
            chip.setTextColor(ContextCompat.getColor(row.getContext(),
                    active ? R.color.white : R.color.sc_on_variant));
            chip.setOnClickListener((View v) -> {
                if (index == selected) return;
                build(row, labels, index, callback);
                callback.onSelect(index);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(NutriScore.dp(row.getContext(), 8));
            row.addView(chip, lp);
        }
    }
}

package com.example.smartcart;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import android.content.res.ColorStateList;

/**
 * Bottom navigation (Home, Scan, My List, History) dari desain.
 * Pakai: BottomNav.setup(this, BottomNav.HOME) setelah setContentView().
 */
public final class BottomNav {

    public static final int HOME = 0, SCAN = 1, LIST = 2, HISTORY = 3;

    private BottomNav() { }

    public static void setup(Activity a, int selected) {
        int[] items = {R.id.navHome, R.id.navScan, R.id.navList, R.id.navHistory};
        int[] pills = {R.id.pillHome, R.id.pillScan, R.id.pillList, R.id.pillHistory};
        int[] icons = {R.id.icHome, R.id.icScan, R.id.icList, R.id.icHistory};
        int[] labels = {R.id.lbHome, R.id.lbScan, R.id.lbList, R.id.lbHistory};

        for (int i = 0; i < items.length; i++) {
            boolean active = i == selected;
            int color = ContextCompat.getColor(a, active ? R.color.primary : R.color.sc_on_variant);
            View pill = a.findViewById(pills[i]);
            pill.setBackgroundResource(active ? R.drawable.bg_nav_pill : 0);
            ImageViewCompat.setImageTintList((ImageView) a.findViewById(icons[i]), ColorStateList.valueOf(color));
            TextView label = a.findViewById(labels[i]);
            label.setTextColor(color);

            final int target = i;
            a.findViewById(items[i]).setOnClickListener(v -> go(a, selected, target));
        }
    }

    private static void go(Activity a, int current, int target) {
        if (target == current) return;
        if (target == SCAN) {
            BarcodeScanner.start(a);
            return;
        }
        Class<?> cls = target == HOME ? MainActivity.class
                : target == LIST ? MyListActivity.class : HistoryActivity.class;
        Intent i = new Intent(a, cls);
        if (target == HOME) {
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        a.startActivity(i);
        a.overridePendingTransition(0, 0);
        // Tab lain ditutup supaya tombol Back dari sini kembali ke Home
        if (current != HOME) a.finish();
    }
}

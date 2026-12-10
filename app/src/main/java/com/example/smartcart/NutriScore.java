package com.example.smartcart;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

/** Warna Nutri-Score sesuai desain (A hijau tua sampai E merah) + helper badge. */
public final class NutriScore {

    private NutriScore() { }

    public static final String[] GRADES = {"a", "b", "c", "d", "e"};

    public static int color(String grade) {
        if (grade == null) return Color.parseColor("#C3C8BE");
        switch (grade) {
            case "a": return Color.parseColor("#038141");
            case "b": return Color.parseColor("#74A526");
            case "c": return Color.parseColor("#F5C000");
            case "d": return Color.parseColor("#E06D00");
            case "e": return Color.parseColor("#D12E15");
            default:  return Color.parseColor("#C3C8BE");
        }
    }

    /** Warna huruf di atas warna Nutri-Score (on-nutri-* di desain). */
    public static int textColor(String grade) {
        if (grade == null) return Color.parseColor("#292D2A");
        switch (grade) {
            case "b": return Color.parseColor("#1A2E05");
            case "c": return Color.parseColor("#292D2A");
            case "d": return Color.parseColor("#272727");
            default:  return Color.WHITE;
        }
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Persegi kecil membulat (radius 8dp) berisi huruf; disembunyikan kalau tidak ada nilainya. */
    public static void bindBadge(TextView badge, String grade) {
        if (grade == null) {
            badge.setVisibility(View.GONE);
            return;
        }
        Context c = badge.getContext();
        badge.setVisibility(View.VISIBLE);
        badge.setText(grade.toUpperCase());
        badge.setTextColor(textColor(grade));
        badge.setPadding(dp(c, 8), dp(c, 2), dp(c, 8), dp(c, 2));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(c, 8));
        bg.setColor(color(grade));
        badge.setBackground(bg);
    }

    public static String describe(String grade) {
        if (grade == null) return "Nutri-Score not available";
        switch (grade) {
            case "a": return "High nutritional quality";
            case "b": return "Good nutritional quality";
            case "c": return "Average nutritional quality";
            case "d": return "Low nutritional quality";
            default:  return "Poor nutritional quality";
        }
    }
}

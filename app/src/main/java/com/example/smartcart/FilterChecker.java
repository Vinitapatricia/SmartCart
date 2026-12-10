package com.example.smartcart;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.smartcart.api.Product;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mencocokkan produk dengan filter yang user pilih di halaman Preferences
 * (alergi, diet, Nutri-Score guard, ultra-processed). Hasilnya daftar peringatan;
 * kalau kosong berarti produk cocok.
 */
public final class FilterChecker {

    private FilterChecker() { }

    public static List<String> check(Context context, Product p) {
        SharedPreferences sp = context.getSharedPreferences(PreferencesActivity.PREFS, Context.MODE_PRIVATE);
        Set<String> allergens = sp.getStringSet("allergens", new HashSet<>());
        Set<String> diets = sp.getStringSet("diets", new HashSet<>());
        List<String> warnings = new ArrayList<>();

        List<String> productAllergens = p.allergensTags != null ? p.allergensTags : new ArrayList<>();
        List<String> analysis = p.ingredientsAnalysisTags != null ? p.ingredientsAnalysisTags : new ArrayList<>();

        // ----- Alergi -----
        for (String a : allergens) {
            for (String tag : allergenTags(a)) {
                if (productAllergens.contains(tag)) {
                    warnings.add("Contains " + a.toLowerCase());
                    break;
                }
            }
        }

        // ----- Diet -----
        if (diets.contains("Vegan") && analysis.contains("en:non-vegan")) {
            warnings.add("Not vegan");
        }
        if ((diets.contains("Vegetarian") || diets.contains("Vegan"))
                && analysis.contains("en:non-vegetarian")) {
            warnings.add("Not vegetarian");
        }
        if (diets.contains("Gluten-Free") && productAllergens.contains("en:gluten")) {
            warnings.add("Contains gluten");
        }
        if (diets.contains("Dairy-Free") && productAllergens.contains("en:milk")) {
            warnings.add("Contains dairy");
        }

        // ----- Nutri-Score guard & ultra-processed -----
        String grade = p.grade();
        if (sp.getBoolean("nutri_guard", false) && ("d".equals(grade) || "e".equals(grade))) {
            warnings.add("Low Nutri-Score (" + grade.toUpperCase() + ")");
        }
        if (sp.getBoolean("flag_upf", false) && p.novaGroup != null && p.novaGroup == 4) {
            warnings.add("Ultra-processed food (NOVA 4)");
        }

        // Hindari duplikat (mis. "Contains milk / lactose" + "Contains dairy" tetap dibiarkan, beda arti)
        return warnings;
    }

    /** Nama alergen di halaman Preferences -> tag alergen Open Food Facts. */
    private static String[] allergenTags(String name) {
        switch (name) {
            case "Peanuts":        return new String[]{"en:peanuts"};
            case "Tree Nuts":      return new String[]{"en:nuts"};
            case "Soy":            return new String[]{"en:soybeans"};
            case "Milk / Lactose": return new String[]{"en:milk"};
            case "Eggs":           return new String[]{"en:eggs"};
            case "Wheat":          return new String[]{"en:gluten"};
            case "Shellfish":      return new String[]{"en:crustaceans", "en:molluscs"};
            case "Sesame":         return new String[]{"en:sesame-seeds"};
            default:               return new String[]{};
        }
    }
}

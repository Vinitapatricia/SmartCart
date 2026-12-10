package com.example.smartcart.api;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Model JSON produk dari Open Food Facts (hanya field yang kita pakai). */
public class Product {

    public String code;

    @SerializedName("product_name")
    public String productName;

    public String brands;
    public String quantity;

    @SerializedName("image_front_small_url")
    public String imageSmallUrl;

    @SerializedName("image_front_url")
    public String imageUrl;

    @SerializedName("nutriscore_grade")
    public String nutriscoreGrade;      // "a".."e", atau "unknown"/"not-applicable"

    @SerializedName("nova_group")
    public Integer novaGroup;           // 1..4

    @SerializedName("ingredients_text")
    public String ingredientsText;

    @SerializedName("allergens_tags")
    public List<String> allergensTags;  // contoh: "en:milk", "en:gluten"

    @SerializedName("ingredients_analysis_tags")
    public List<String> ingredientsAnalysisTags; // "en:vegan", "en:non-vegetarian", ...

    @SerializedName("categories_tags")
    public List<String> categoriesTags;

    public Nutriments nutriments;

    public static class Nutriments {
        @SerializedName("energy-kcal_100g") public Double energyKcal;
        @SerializedName("fat_100g") public Double fat;
        @SerializedName("saturated-fat_100g") public Double saturatedFat;
        @SerializedName("carbohydrates_100g") public Double carbs;
        @SerializedName("sugars_100g") public Double sugars;
        @SerializedName("fiber_100g") public Double fiber;
        @SerializedName("proteins_100g") public Double proteins;
        @SerializedName("salt_100g") public Double salt;
    }

    // ---------- Helper ----------

    public String displayName() {
        return productName == null || productName.trim().isEmpty() ? "Unnamed product" : productName.trim();
    }

    public String displayBrand() {
        if (brands == null || brands.trim().isEmpty()) return "";
        // "Nestle,Nescafe" -> "Nestle"
        return brands.split(",")[0].trim();
    }

    /** Nutri-Score huruf kecil "a".."e", atau null kalau tidak ada. */
    public String grade() {
        if (nutriscoreGrade == null) return null;
        String g = nutriscoreGrade.trim().toLowerCase();
        return g.matches("[a-e]") ? g : null;
    }

    public String thumbnail() {
        return imageSmallUrl != null ? imageSmallUrl : imageUrl;
    }
}

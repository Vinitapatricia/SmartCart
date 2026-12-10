package com.example.smartcart.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** Endpoint Open Food Facts yang dipakai aplikasi. Dokumentasi: https://openfoodfacts.github.io/openfoodfacts-server/api/ */
public interface OpenFoodFactsApi {

    String FIELDS = "code,product_name,brands,quantity,image_front_small_url,image_front_url,"
            + "nutriscore_grade,nova_group,ingredients_text,allergens_tags,"
            + "ingredients_analysis_tags,categories_tags,nutriments";

    /** Ambil satu produk berdasarkan barcode (hasil scan). */
    @GET("api/v2/product/{barcode}.json")
    Call<ProductResponse> getProduct(@Path("barcode") String barcode,
                                     @Query("fields") String fields);

    /** Cari produk berdasarkan nama. */
    @GET("cgi/search.pl")
    Call<SearchResponse> search(@Query("search_terms") String terms,
                                @Query("fields") String fields,
                                @Query("search_simple") int simple,
                                @Query("action") String action,
                                @Query("json") int json,
                                @Query("page_size") int pageSize);
}

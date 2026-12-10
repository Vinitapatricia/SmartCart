package com.example.smartcart.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Membuat satu instance Retrofit untuk seluruh aplikasi. */
public final class ApiClient {

    private static OpenFoodFactsApi api;

    private ApiClient() { }

    public static synchronized OpenFoodFactsApi get() {
        if (api == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    // Open Food Facts meminta aplikasi memakai User-Agent sendiri
                    .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                            .header("User-Agent", "SmartCart/1.0 (Android; student project)")
                            .build()))
                    .build();

            api = new Retrofit.Builder()
                    .baseUrl("https://world.openfoodfacts.org/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(OpenFoodFactsApi.class);
        }

        return api;
    }
}

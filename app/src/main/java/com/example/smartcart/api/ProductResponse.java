package com.example.smartcart.api;

/** Balasan GET /api/v2/product/{barcode}.json  (status 1 = ditemukan, 0 = tidak ada). */
public class ProductResponse {
    public int status;
    public Product product;
}

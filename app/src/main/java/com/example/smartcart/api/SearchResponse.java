package com.example.smartcart.api;

import java.util.List;

/** Balasan GET /cgi/search.pl */
public class SearchResponse {
    public int count;
    public List<Product> products;
}

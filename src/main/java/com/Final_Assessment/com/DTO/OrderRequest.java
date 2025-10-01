package com.Final_Assessment.com.DTO;

import java.util.Map;

public class OrderRequest {
    private Map<String, Integer> products;

    public Map<String, Integer> getProducts() {
        return products;
    }
    public void setProducts(Map<String, Integer> products) {
        this.products = products;
    }
}
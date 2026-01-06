package com.example.benchmark.dto;

import java.math.BigDecimal;

public class ItemDTO {
    public Long id;
    public String sku;
    public String name;
    public BigDecimal price;
    public Integer stock;
    public Long categoryId;
    public String categoryCode;
    public String categoryName;

    public ItemDTO(Long id, String sku, String name, BigDecimal price, Integer stock,
                   Long categoryId, String categoryCode, String categoryName) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
    }
}

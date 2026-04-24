package com.nitjsr.apitests.models.product;

import java.math.BigDecimal;

public class ProductRequest {
    private String name;
    private String category;
    private String brand;
    private BigDecimal price;
    private Integer availableQuantity;
    private boolean inStock;

    public ProductRequest() {}

    public ProductRequest(String name, String category, String brand, BigDecimal price, Integer availableQuantity, boolean inStock) {
        this.name = name;
        this.category = category;
        this.brand = brand;
        this.price = price;
        this.availableQuantity = availableQuantity;
        this.inStock = inStock;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String name;
        private String category;
        private String brand;
        private BigDecimal price;
        private Integer availableQuantity;
        private boolean inStock;

        public Builder name(String name) { this.name = name; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder brand(String brand) { this.brand = brand; return this; }
        public Builder price(BigDecimal price) { this.price = price; return this; }
        public Builder availableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; return this; }
        public Builder inStock(boolean inStock) { this.inStock = inStock; return this; }
        public ProductRequest build() { return new ProductRequest(name, category, brand, price, availableQuantity, inStock); }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public boolean isInStock() { return inStock; }
    public void setInStock(boolean inStock) { this.inStock = inStock; }
}

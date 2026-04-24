package com.nitjsr.apitests.models.cart;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {
    private Long customerId;
    private int totalItems;
    private BigDecimal totalAmount;
    private List<CartLineItem> items;

    public CartResponse() {}

    public static class CartLineItem {
        private Long productId;
        private String productName;
        private String category;
        private String brand;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal lineTotal;

        public CartLineItem() {}

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<CartLineItem> getItems() { return items; }
    public void setItems(List<CartLineItem> items) { this.items = items; }
}

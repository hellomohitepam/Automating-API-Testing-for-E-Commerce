package com.nitjsr.apitests.models.inventory;

public class InventoryItemRequest {
    private Long productId;
    private Integer availableQuantity;
    private Integer reorderLevel;

    public InventoryItemRequest() {}

    public InventoryItemRequest(Long productId, Integer availableQuantity, Integer reorderLevel) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reorderLevel = reorderLevel;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long productId;
        private Integer availableQuantity;
        private Integer reorderLevel;

        public Builder productId(Long productId) { this.productId = productId; return this; }
        public Builder availableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; return this; }
        public Builder reorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; return this; }
        public InventoryItemRequest build() { return new InventoryItemRequest(productId, availableQuantity, reorderLevel); }
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }
}

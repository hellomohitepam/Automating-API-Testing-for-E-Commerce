package com.nitjsr.apitests.models.inventory;

public class StockReservationRequest {
    private Long sellerId;
    private Long productId;
    private Integer quantity;

    public StockReservationRequest() {}

    public StockReservationRequest(Long sellerId, Long productId, Integer quantity) {
        this.sellerId = sellerId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long sellerId;
        private Long productId;
        private Integer quantity;

        public Builder sellerId(Long sellerId) { this.sellerId = sellerId; return this; }
        public Builder productId(Long productId) { this.productId = productId; return this; }
        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public StockReservationRequest build() { return new StockReservationRequest(sellerId, productId, quantity); }
    }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

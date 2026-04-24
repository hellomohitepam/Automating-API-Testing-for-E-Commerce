package com.nitjsr.apitests.models.order;

import java.util.List;

public class CreateOrderRequest {
    private Long customerId;
    private Long sellerId;
    private List<OrderItemRequest> items;

    public CreateOrderRequest() {}

    public CreateOrderRequest(Long customerId, Long sellerId, List<OrderItemRequest> items) {
        this.customerId = customerId;
        this.sellerId = sellerId;
        this.items = items;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long customerId;
        private Long sellerId;
        private List<OrderItemRequest> items;

        public Builder customerId(Long customerId) { this.customerId = customerId; return this; }
        public Builder sellerId(Long sellerId) { this.sellerId = sellerId; return this; }
        public Builder items(List<OrderItemRequest> items) { this.items = items; return this; }
        public CreateOrderRequest build() { return new CreateOrderRequest(customerId, sellerId, items); }
    }

    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;

        public OrderItemRequest() {}

        public OrderItemRequest(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long productId;
            private Integer quantity;

            public Builder productId(Long productId) { this.productId = productId; return this; }
            public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
            public OrderItemRequest build() { return new OrderItemRequest(productId, quantity); }
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}

package com.nitjsr.apitests.models.cart;

public class UpdateCartItemRequest {
    private Integer quantity;

    public UpdateCartItemRequest() {}

    public UpdateCartItemRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Integer quantity;

        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public UpdateCartItemRequest build() { return new UpdateCartItemRequest(quantity); }
    }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

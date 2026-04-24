package com.nitjsr.apitests.utils;

import com.nitjsr.apitests.models.auth.CustomerRegistrationRequest;
import com.nitjsr.apitests.models.auth.SellerRegistrationRequest;
import com.nitjsr.apitests.models.cart.CartItemRequest;
import com.nitjsr.apitests.models.customer.CustomerRequest;
import com.nitjsr.apitests.models.inventory.InventoryItemRequest;
import com.nitjsr.apitests.models.order.CreateOrderRequest;
import com.nitjsr.apitests.models.product.ProductRequest;
import com.nitjsr.apitests.models.seller.SellerRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class for generating test data
 */
public class TestDataGenerator {

    private static final Random random = new Random();

    private static final String[] CITIES = {
            "New York", "Los Angeles", "Chicago", "Houston", "Phoenix",
            "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose"
    };

    private static final String[] CATEGORIES = {
            "Electronics", "Clothing", "Books", "Home & Garden", "Sports",
            "Toys", "Automotive", "Health", "Beauty", "Food"
    };

    private static final String[] BRANDS = {
            "TechBrand", "FashionCo", "BookWorld", "HomeStyle", "SportsPro",
            "ToyMaster", "AutoParts", "HealthPlus", "BeautyGlow", "FreshFood"
    };

    /**
     * Generate unique email
     */
    public static String generateEmail(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
    }

    /**
     * Generate unique name
     */
    public static String generateName(String prefix) {
        return prefix + "_" + System.currentTimeMillis();
    }

    /**
     * Get random city
     */
    public static String getRandomCity() {
        return CITIES[random.nextInt(CITIES.length)];
    }

    /**
     * Get random category
     */
    public static String getRandomCategory() {
        return CATEGORIES[random.nextInt(CATEGORIES.length)];
    }

    /**
     * Get random brand
     */
    public static String getRandomBrand() {
        return BRANDS[random.nextInt(BRANDS.length)];
    }

    /**
     * Generate random price
     */
    public static BigDecimal generatePrice(double min, double max) {
        double price = min + (max - min) * random.nextDouble();
        return BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Generate random quantity
     */
    public static int generateQuantity(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Create a random customer registration request
     */
    public static CustomerRegistrationRequest createRandomCustomerRegistration() {
        return CustomerRegistrationRequest.builder()
                .fullName(generateName("Customer"))
                .email(generateEmail("customer"))
                .city(getRandomCity())
                .password("Test@123456")
                .build();
    }

    /**
     * Create a random seller registration request
     */
    public static SellerRegistrationRequest createRandomSellerRegistration() {
        return SellerRegistrationRequest.builder()
                .sellerName(generateName("Seller"))
                .email(generateEmail("seller"))
                .companyName(generateName("Company") + " Inc")
                .password("Test@123456")
                .build();
    }

    /**
     * Create a random customer request
     */
    public static CustomerRequest createRandomCustomer() {
        return CustomerRequest.builder()
                .fullName(generateName("Customer"))
                .email(generateEmail("customer"))
                .city(getRandomCity())
                .build();
    }

    /**
     * Create a random seller request
     */
    public static SellerRequest createRandomSeller() {
        return SellerRequest.builder()
                .sellerName(generateName("Seller"))
                .email(generateEmail("seller"))
                .companyName(generateName("Company") + " Inc")
                .build();
    }

    /**
     * Create a random product request
     */
    public static ProductRequest createRandomProduct() {
        return ProductRequest.builder()
                .name(generateName("Product"))
                .category(getRandomCategory())
                .brand(getRandomBrand())
                .price(generatePrice(9.99, 999.99))
                .availableQuantity(generateQuantity(10, 500))
                .inStock(true)
                .build();
    }

    /**
     * Create a cart item request
     */
    public static CartItemRequest createCartItem(Long productId, int quantity) {
        return CartItemRequest.builder()
                .productId(productId)
                .quantity(quantity)
                .build();
    }

    /**
     * Create an inventory item request
     */
    public static InventoryItemRequest createInventoryItem(Long productId, int quantity, int reorderLevel) {
        return InventoryItemRequest.builder()
                .productId(productId)
                .availableQuantity(quantity)
                .reorderLevel(reorderLevel)
                .build();
    }

    /**
     * Create an order request
     */
    public static CreateOrderRequest createOrder(Long customerId, Long sellerId, Long productId, int quantity) {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(quantity)
                .build();

        return CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Arrays.asList(item))
                .build();
    }
}

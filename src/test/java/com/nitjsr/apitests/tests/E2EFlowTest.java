package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.auth.AuthResponse;
import com.nitjsr.apitests.models.auth.CustomerRegistrationRequest;
import com.nitjsr.apitests.models.auth.LoginRequest;
import com.nitjsr.apitests.models.auth.SellerRegistrationRequest;
import com.nitjsr.apitests.models.cart.CartItemRequest;
import com.nitjsr.apitests.models.inventory.InventoryItemRequest;
import com.nitjsr.apitests.models.order.PlaceOrderRequest;
import com.nitjsr.apitests.models.product.ProductRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * End-to-End Test Flow for E-commerce Application
 * Tests complete user journey from registration to order placement
 */
public class E2EFlowTest extends BaseTest {

    // Customer data
    private String customerEmail;
    private String customerPassword = "Customer@123";
    private String customerToken;
    private Long customerId;

    // Seller data
    private String sellerEmail;
    private String sellerPassword = "Seller@123";
    private String sellerToken;
    private Long sellerId;

    // Product data
    private Long productId1;
    private Long productId2;
    private Long productId3;

    // Order data
    private Long orderId;

    @BeforeClass
    public void setup() {
        customerEmail = generateUniqueEmail("e2ecustomer");
        sellerEmail = generateUniqueEmail("e2eseller");
    }

    // ==================== Step 1: User Registration ====================

    @Test(priority = 1, description = "E2E Step 1a: Register a new customer")
    public void step1a_RegisterCustomer() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("E2E Test Customer")
                .email(customerEmail)
                .city("New York")
                .password(customerPassword)
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("role", equalTo("CUSTOMER"))
                .body("profileId", notNullValue());

        customerToken = response.jsonPath().getString("token");
        customerId = response.jsonPath().getLong("profileId");

        assertNotNull(customerToken, "Customer token should not be null");
        assertNotNull(customerId, "Customer ID should not be null");

        System.out.println("✓ Customer registered successfully");
        System.out.println("  Customer ID: " + customerId);
        System.out.println("  Email: " + customerEmail);
    }

    @Test(priority = 2, description = "E2E Step 1b: Register a new seller")
    public void step1b_RegisterSeller() {
        SellerRegistrationRequest request = SellerRegistrationRequest.builder()
                .sellerName("E2E Test Seller")
                .email(sellerEmail)
                .companyName("E2E Test Company Inc")
                .password(sellerPassword)
                .build();

        Response response = doPost("/auth/register/seller", request);

        response.then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("role", equalTo("SELLER"))
                .body("profileId", notNullValue());

        sellerToken = response.jsonPath().getString("token");
        sellerId = response.jsonPath().getLong("profileId");

        assertNotNull(sellerToken, "Seller token should not be null");
        assertNotNull(sellerId, "Seller ID should not be null");

        System.out.println("✓ Seller registered successfully");
        System.out.println("  Seller ID: " + sellerId);
        System.out.println("  Email: " + sellerEmail);
    }

    // ==================== Step 2: User Login ====================

    @Test(priority = 10, dependsOnMethods = "step1a_RegisterCustomer", description = "E2E Step 2a: Customer login")
    public void step2a_CustomerLogin() {
        LoginRequest request = LoginRequest.builder()
                .email(customerEmail)
                .password(customerPassword)
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("email", equalTo(customerEmail));

        customerToken = response.jsonPath().getString("token");

        System.out.println("✓ Customer logged in successfully");
    }

    @Test(priority = 11, dependsOnMethods = "step1b_RegisterSeller", description = "E2E Step 2b: Seller login")
    public void step2b_SellerLogin() {
        LoginRequest request = LoginRequest.builder()
                .email(sellerEmail)
                .password(sellerPassword)
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("email", equalTo(sellerEmail));

        sellerToken = response.jsonPath().getString("token");

        System.out.println("✓ Seller logged in successfully");
    }

    // ==================== Step 3: Seller Creates Products ====================

    @Test(priority = 20, dependsOnMethods = "step2b_SellerLogin", description = "E2E Step 3a: Seller creates first product")
    public void step3a_CreateProduct1() {
        ProductRequest product = ProductRequest.builder()
                .name("E2E Laptop Pro")
                .category("Electronics")
                .brand("TechBrand")
                .price(new BigDecimal("999.99"))
                .availableQuantity(50)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=" + sellerId, product);

        response.then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("name", equalTo("E2E Laptop Pro"));

        productId1 = response.jsonPath().getLong("id");

        System.out.println("✓ Product 1 created: E2E Laptop Pro (ID: " + productId1 + ")");
    }

    @Test(priority = 21, dependsOnMethods = "step2b_SellerLogin", description = "E2E Step 3b: Seller creates second product")
    public void step3b_CreateProduct2() {
        ProductRequest product = ProductRequest.builder()
                .name("E2E Wireless Mouse")
                .category("Electronics")
                .brand("TechBrand")
                .price(new BigDecimal("49.99"))
                .availableQuantity(200)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=" + sellerId, product);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        productId2 = response.jsonPath().getLong("id");

        System.out.println("✓ Product 2 created: E2E Wireless Mouse (ID: " + productId2 + ")");
    }

    @Test(priority = 22, dependsOnMethods = "step2b_SellerLogin", description = "E2E Step 3c: Seller creates third product")
    public void step3c_CreateProduct3() {
        ProductRequest product = ProductRequest.builder()
                .name("E2E USB Cable")
                .category("Accessories")
                .brand("CableCo")
                .price(new BigDecimal("9.99"))
                .availableQuantity(500)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=" + sellerId, product);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        productId3 = response.jsonPath().getLong("id");

        System.out.println("✓ Product 3 created: E2E USB Cable (ID: " + productId3 + ")");
    }

    // ==================== Step 4: Seller Adds Inventory ====================

    @Test(priority = 30, dependsOnMethods = {"step3a_CreateProduct1"}, description = "E2E Step 4: Seller adds inventory")
    public void step4_AddInventory() {
        InventoryItemRequest inventory = InventoryItemRequest.builder()
                .productId(productId1)
                .availableQuantity(100)
                .reorderLevel(10)
                .build();

        Response response = doPost("/sellers/" + sellerId + "/inventory", inventory);

        response.then()
                .statusCode(201)
                .body("productId", equalTo(productId1.intValue()))
                .body("availableQuantity", equalTo(100));

        System.out.println("✓ Inventory added for product " + productId1);
    }

    // ==================== Step 5: Customer Browses Products ====================

    @Test(priority = 40, dependsOnMethods = {"step3a_CreateProduct1", "step3b_CreateProduct2"}, description = "E2E Step 5a: Customer searches products")
    public void step5a_SearchProducts() {
        Response response = doGet("/products/search?category=Electronics");

        response.then()
                .statusCode(200)
                .body("products", not(empty()));

        int totalResults = response.jsonPath().getInt("totalResults");
        System.out.println("✓ Product search returned " + totalResults + " results");
    }

    @Test(priority = 41, dependsOnMethods = "step3a_CreateProduct1", description = "E2E Step 5b: Customer views product details")
    public void step5b_ViewProductDetails() {
        Response response = doGet("/products/" + productId1);

        response.then()
                .statusCode(200)
                .body("id", equalTo(productId1.intValue()))
                .body("name", equalTo("E2E Laptop Pro"))
                .body("price", equalTo(999.99f))
                .body("inStock", equalTo(true));

        System.out.println("✓ Product details retrieved for: " + response.jsonPath().getString("name"));
    }

    // ==================== Step 6: Customer Adds Items to Cart ====================

    @Test(priority = 50, dependsOnMethods = {"step2a_CustomerLogin", "step3a_CreateProduct1"}, description = "E2E Step 6a: Add first item to cart")
    public void step6a_AddFirstItemToCart() {
        CartItemRequest item = CartItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", item);

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", greaterThanOrEqualTo(1))
                .body("items", not(empty()));

        System.out.println("✓ Added E2E Laptop Pro to cart");
    }

    @Test(priority = 51, dependsOnMethods = {"step6a_AddFirstItemToCart", "step3b_CreateProduct2"}, description = "E2E Step 6b: Add second item to cart")
    public void step6b_AddSecondItemToCart() {
        CartItemRequest item = CartItemRequest.builder()
                .productId(productId2)
                .quantity(2)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", item);

        response.then()
                .statusCode(200)
                .body("totalItems", greaterThanOrEqualTo(2));

        System.out.println("✓ Added 2x E2E Wireless Mouse to cart");
    }

    @Test(priority = 52, dependsOnMethods = "step6b_AddSecondItemToCart", description = "E2E Step 6c: View cart")
    public void step6c_ViewCart() {
        Response response = doGet("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", greaterThanOrEqualTo(2))
                .body("totalAmount", notNullValue())
                .body("items", not(empty()));

        BigDecimal totalAmount = new BigDecimal(response.jsonPath().getString("totalAmount"));
        int totalItems = response.jsonPath().getInt("totalItems");

        System.out.println("✓ Cart viewed");
        System.out.println("  Total Items: " + totalItems);
        System.out.println("  Total Amount: $" + totalAmount);
    }

    // ==================== Step 7: Customer Places Order ====================

    @Test(priority = 60, dependsOnMethods = "step6c_ViewCart", description = "E2E Step 7: Customer places order")
    public void step7_PlaceOrder() {
        PlaceOrderRequest.OrderItemRequest item1 = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        PlaceOrderRequest.OrderItemRequest item2 = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId2)
                .quantity(2)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Arrays.asList(item1, item2))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("customerId", equalTo(customerId.intValue()))
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("status", notNullValue())
                .body("totalAmount", notNullValue())
                .body("items.size()", equalTo(2));

        orderId = response.jsonPath().getLong("id");
        String status = response.jsonPath().getString("status");
        String totalAmount = response.jsonPath().getString("totalAmount");

        System.out.println("✓ Order placed successfully!");
        System.out.println("  Order ID: " + orderId);
        System.out.println("  Status: " + status);
        System.out.println("  Total Amount: $" + totalAmount);
    }

    // ==================== Step 8: View Order Details ====================

    @Test(priority = 70, dependsOnMethods = "step7_PlaceOrder", description = "E2E Step 8a: Customer views order details")
    public void step8a_ViewOrderDetails() {
        Response response = doGet("/customers/" + customerId + "/orders/" + orderId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(orderId.intValue()))
                .body("customerId", equalTo(customerId.intValue()))
                .body("items", not(empty()));

        System.out.println("✓ Order details retrieved for order " + orderId);
    }

    @Test(priority = 71, dependsOnMethods = "step7_PlaceOrder", description = "E2E Step 8b: Customer views all orders")
    public void step8b_ViewAllOrders() {
        Response response = doGet("/customers/" + customerId + "/orders");

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].customerId", equalTo(customerId.intValue()));

        int orderCount = response.jsonPath().getList("$").size();
        System.out.println("✓ Customer has " + orderCount + " order(s)");
    }

    // ==================== Step 9: Verify Profile ====================

    @Test(priority = 80, dependsOnMethods = "step2a_CustomerLogin", description = "E2E Step 9: Verify customer profile")
    public void step9_VerifyCustomerProfile() {
        Response response = doGetWithAuth("/auth/me", customerToken);

        response.then()
                .statusCode(200)
                .body("email", equalTo(customerEmail))
                .body("role", equalTo("CUSTOMER"))
                .body("profileId", equalTo(customerId.intValue()));

        System.out.println("✓ Customer profile verified");
    }

    // ==================== Step 10: Clear Cart ====================

    @Test(priority = 90, dependsOnMethods = "step7_PlaceOrder", description = "E2E Step 10: Clear cart after order")
    public void step10_ClearCart() {
        Response response = doDelete("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("totalItems", equalTo(0))
                .body("items", empty());

        System.out.println("✓ Cart cleared after order");
    }

    // ==================== Summary ====================

    @Test(priority = 100, dependsOnMethods = {"step8b_ViewAllOrders", "step10_ClearCart"}, description = "E2E Test Summary")
    public void testSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("E2E TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("Customer Email: " + customerEmail);
        System.out.println("Customer ID: " + customerId);
        System.out.println("Seller Email: " + sellerEmail);
        System.out.println("Seller ID: " + sellerId);
        System.out.println("Products Created: 3");
        System.out.println("  - Product 1 ID: " + productId1);
        System.out.println("  - Product 2 ID: " + productId2);
        System.out.println("  - Product 3 ID: " + productId3);
        System.out.println("Order ID: " + orderId);
        System.out.println("=".repeat(60));
        System.out.println("✓ All E2E tests completed successfully!");
        System.out.println("=".repeat(60));
    }
}


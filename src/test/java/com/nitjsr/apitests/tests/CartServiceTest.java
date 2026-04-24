package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.cart.CartItemRequest;
import com.nitjsr.apitests.models.cart.UpdateCartItemRequest;
import com.nitjsr.apitests.models.customer.CustomerRequest;
import com.nitjsr.apitests.models.product.ProductRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Cart Service (/customers/{customerId}/cart)
 */
public class CartServiceTest extends BaseTest {

    private Long customerId;
    private Long productId1;
    private Long productId2;

    @BeforeClass
    public void setup() {
        // Create a customer
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("CartCustomer"))
                .email(generateUniqueEmail("cartcustomer"))
                .city("San Francisco")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        if (customerResponse.getStatusCode() == 201) {
            customerId = customerResponse.jsonPath().getLong("id");
        }

        // Create products for cart
        ProductRequest product1 = ProductRequest.builder()
                .name(generateUniqueName("CartProduct1"))
                .category("Electronics")
                .brand("Brand1")
                .price(new BigDecimal("99.99"))
                .availableQuantity(100)
                .inStock(true)
                .build();

        Response productResponse1 = doPost("/products/", product1);
        if (productResponse1.getStatusCode() == 200) {
            productId1 = productResponse1.jsonPath().getLong("id");
        }

        ProductRequest product2 = ProductRequest.builder()
                .name(generateUniqueName("CartProduct2"))
                .category("Clothing")
                .brand("Brand2")
                .price(new BigDecimal("49.99"))
                .availableQuantity(50)
                .inStock(true)
                .build();

        Response productResponse2 = doPost("/products/", product2);
        if (productResponse2.getStatusCode() == 200) {
            productId2 = productResponse2.jsonPath().getLong("id");
        }
    }

    // ==================== Get Cart Tests ====================

    @Test(priority = 1, description = "Get empty cart for new customer")
    public void testGetCart_Empty() {
        if (customerId == null) {
            throw new RuntimeException("Setup failed - customerId is null");
        }

        Response response = doGet("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", equalTo(0))
                .body("items", empty());
    }

    @Test(priority = 2, description = "Get cart for non-existent customer")
    public void testGetCart_CustomerNotFound() {
        Response response = doGet("/customers/99999999/cart");

        response.then()
                .statusCode(404);
    }

    // ==================== Add to Cart Tests ====================

    @Test(priority = 10, description = "Add item to cart successfully")
    public void testAddToCart_Success() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId1)
                .quantity(2)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", greaterThanOrEqualTo(1))
                .body("items", not(empty()))
                .body("items[0].productId", equalTo(productId1.intValue()))
                .body("items[0].quantity", equalTo(2));
    }

    @Test(priority = 11, dependsOnMethods = "testAddToCart_Success", description = "Add second item to cart")
    public void testAddToCart_SecondItem() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId2)
                .quantity(1)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", greaterThanOrEqualTo(2))
                .body("items.size()", greaterThanOrEqualTo(2));
    }

    @Test(priority = 12, description = "Add item with zero quantity")
    public void testAddToCart_ZeroQuantity() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId1)
                .quantity(0)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 13, description = "Add item with negative quantity")
    public void testAddToCart_NegativeQuantity() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId1)
                .quantity(-1)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 14, description = "Add item with null product ID")
    public void testAddToCart_NullProductId() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(null)
                .quantity(1)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 15, description = "Add item to cart for non-existent customer")
    public void testAddToCart_CustomerNotFound() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        Response response = doPost("/customers/99999999/cart/items", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 16, description = "Add non-existent product to cart")
    public void testAddToCart_ProductNotFound() {
        CartItemRequest request = CartItemRequest.builder()
                .productId(99999999L)
                .quantity(1)
                .build();

        Response response = doPost("/customers/" + customerId + "/cart/items", request);

        response.then()
                .statusCode(404);
    }

    // ==================== Update Cart Item Tests ====================

    @Test(priority = 20, dependsOnMethods = "testAddToCart_Success", description = "Update cart item quantity successfully")
    public void testUpdateCartItem_Success() {
        UpdateCartItemRequest request = UpdateCartItemRequest.builder()
                .quantity(5)
                .build();

        Response response = doPut("/customers/" + customerId + "/cart/items/" + productId1, request);

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("items.find { it.productId == " + productId1 + " }.quantity", equalTo(5));
    }

    @Test(priority = 21, description = "Update cart item with zero quantity")
    public void testUpdateCartItem_ZeroQuantity() {
        UpdateCartItemRequest request = UpdateCartItemRequest.builder()
                .quantity(0)
                .build();

        Response response = doPut("/customers/" + customerId + "/cart/items/" + productId1, request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 22, description = "Update cart item for non-existent customer")
    public void testUpdateCartItem_CustomerNotFound() {
        UpdateCartItemRequest request = UpdateCartItemRequest.builder()
                .quantity(3)
                .build();

        Response response = doPut("/customers/99999999/cart/items/" + productId1, request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 23, description = "Update non-existent product in cart")
    public void testUpdateCartItem_ProductNotInCart() {
        UpdateCartItemRequest request = UpdateCartItemRequest.builder()
                .quantity(3)
                .build();

        Response response = doPut("/customers/" + customerId + "/cart/items/99999999", request);

        response.then()
                .statusCode(404);
    }

    // ==================== Remove Cart Item Tests ====================

    @Test(priority = 30, dependsOnMethods = "testAddToCart_SecondItem", description = "Remove item from cart successfully")
    public void testRemoveCartItem_Success() {
        Response response = doDelete("/customers/" + customerId + "/cart/items/" + productId2);

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()));
    }

    @Test(priority = 31, description = "Remove item from cart for non-existent customer")
    public void testRemoveCartItem_CustomerNotFound() {
        Response response = doDelete("/customers/99999999/cart/items/" + productId1);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 32, description = "Remove non-existent product from cart")
    public void testRemoveCartItem_ProductNotInCart() {
        Response response = doDelete("/customers/" + customerId + "/cart/items/99999999");

        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        // May return success (no-op) or 404
    }

    // ==================== Clear Cart Tests ====================

    @Test(priority = 40, dependsOnMethods = "testRemoveCartItem_Success", description = "Clear cart successfully")
    public void testClearCart_Success() {
        // First add an item to clear
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();
        doPost("/customers/" + customerId + "/cart/items", request);

        // Now clear the cart
        Response response = doDelete("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("customerId", equalTo(customerId.intValue()))
                .body("totalItems", equalTo(0))
                .body("items", empty());
    }

    @Test(priority = 41, description = "Clear cart for non-existent customer")
    public void testClearCart_CustomerNotFound() {
        Response response = doDelete("/customers/99999999/cart");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 42, description = "Clear already empty cart")
    public void testClearCart_AlreadyEmpty() {
        // Cart should be empty from previous test
        Response response = doDelete("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("totalItems", equalTo(0))
                .body("items", empty());
    }

    // ==================== Get Cart After Operations Tests ====================

    @Test(priority = 50, dependsOnMethods = "testClearCart_Success", description = "Verify cart is empty after clear")
    public void testGetCart_AfterClear() {
        Response response = doGet("/customers/" + customerId + "/cart");

        response.then()
                .statusCode(200)
                .body("totalItems", equalTo(0))
                .body("items", empty());
    }

    // Getter methods
    public Long getCustomerId() {
        return customerId;
    }

    public Long getProductId1() {
        return productId1;
    }

    public Long getProductId2() {
        return productId2;
    }
}


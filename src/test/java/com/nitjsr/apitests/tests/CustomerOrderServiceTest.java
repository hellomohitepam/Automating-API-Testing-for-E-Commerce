package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.customer.CustomerRequest;
import com.nitjsr.apitests.models.order.PlaceOrderRequest;
import com.nitjsr.apitests.models.product.ProductRequest;
import com.nitjsr.apitests.models.seller.SellerRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Customer Order Service (/customers/{customerId}/orders)
 */
public class CustomerOrderServiceTest extends BaseTest {

    private Long customerId;
    private Long sellerId;
    private Long productId1;
    private Long productId2;
    private Long createdOrderId;

    @BeforeClass
    public void setup() {
        // Create a customer
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("CustomerOrderCustomer"))
                .email(generateUniqueEmail("customerordercustomer"))
                .city("Boston")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        if (customerResponse.getStatusCode() == 201) {
            customerId = customerResponse.jsonPath().getLong("id");
        }

        // Create a seller
        SellerRequest sellerRequest = SellerRequest.builder()
                .sellerName(generateUniqueName("CustomerOrderSeller"))
                .email(generateUniqueEmail("customerorderseller"))
                .companyName("Customer Order Test Company")
                .build();

        Response sellerResponse = doPost("/sellers", sellerRequest);
        if (sellerResponse.getStatusCode() == 201) {
            sellerId = sellerResponse.jsonPath().getLong("id");
        }

        // Create products
        ProductRequest product1 = ProductRequest.builder()
                .name(generateUniqueName("CustOrderProduct1"))
                .category("Electronics")
                .brand("CustBrand1")
                .price(new BigDecimal("199.99"))
                .availableQuantity(100)
                .inStock(true)
                .build();

        Response productResponse1 = doPost("/products/", product1);
        if (productResponse1.getStatusCode() == 200) {
            productId1 = productResponse1.jsonPath().getLong("id");
        }

        ProductRequest product2 = ProductRequest.builder()
                .name(generateUniqueName("CustOrderProduct2"))
                .category("Clothing")
                .brand("CustBrand2")
                .price(new BigDecimal("79.99"))
                .availableQuantity(50)
                .inStock(true)
                .build();

        Response productResponse2 = doPost("/products/", product2);
        if (productResponse2.getStatusCode() == 200) {
            productId2 = productResponse2.jsonPath().getLong("id");
        }
    }

    // ==================== Place Order Tests ====================

    @Test(priority = 1, description = "Place order for customer successfully")
    public void testPlaceOrder_Success() {
        if (customerId == null || sellerId == null || productId1 == null) {
            throw new RuntimeException("Setup failed - required IDs are null");
        }

        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(2)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("customerId", equalTo(customerId.intValue()))
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("status", notNullValue())
                .body("totalAmount", notNullValue())
                .body("createdAt", notNullValue())
                .body("items", not(empty()))
                .body("items[0].productId", equalTo(productId1.intValue()))
                .body("items[0].quantity", equalTo(2));

        createdOrderId = response.jsonPath().getLong("id");
        assertNotNull(createdOrderId, "Order ID should not be null");
    }

    @Test(priority = 2, description = "Place order with multiple items")
    public void testPlaceOrder_MultipleItems() {
        PlaceOrderRequest.OrderItemRequest item1 = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        PlaceOrderRequest.OrderItemRequest item2 = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId2)
                .quantity(3)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Arrays.asList(item1, item2))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(201)
                .body("items.size()", equalTo(2));
    }

    @Test(priority = 3, description = "Place order with empty items")
    public void testPlaceOrder_EmptyItems() {
        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.emptyList())
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 4, description = "Place order with null seller ID")
    public void testPlaceOrder_NullSellerId() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(null)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 5, description = "Place order for non-existent customer")
    public void testPlaceOrder_CustomerNotFound() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/99999999/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 6, description = "Place order with non-existent seller")
    public void testPlaceOrder_SellerNotFound() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(1)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(99999999L)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 7, description = "Place order with non-existent product")
    public void testPlaceOrder_ProductNotFound() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(99999999L)
                .quantity(1)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 8, description = "Place order with zero quantity")
    public void testPlaceOrder_ZeroQuantity() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(0)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 9, description = "Place order with negative quantity")
    public void testPlaceOrder_NegativeQuantity() {
        PlaceOrderRequest.OrderItemRequest item = PlaceOrderRequest.OrderItemRequest.builder()
                .productId(productId1)
                .quantity(-1)
                .build();

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/customers/" + customerId + "/orders", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Get Order Tests ====================

    @Test(priority = 20, dependsOnMethods = "testPlaceOrder_Success", description = "Get order by ID for customer")
    public void testGetOrder_Success() {
        Response response = doGet("/customers/" + customerId + "/orders/" + createdOrderId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdOrderId.intValue()))
                .body("customerId", equalTo(customerId.intValue()))
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("status", notNullValue())
                .body("totalAmount", notNullValue())
                .body("items", not(empty()));
    }

    @Test(priority = 21, description = "Get order with non-existent customer")
    public void testGetOrder_CustomerNotFound() {
        Response response = doGet("/customers/99999999/orders/" + createdOrderId);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 22, description = "Get order with non-existent order ID")
    public void testGetOrder_OrderNotFound() {
        Response response = doGet("/customers/" + customerId + "/orders/99999999");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 23, description = "Get order that belongs to different customer")
    public void testGetOrder_WrongCustomer() {
        // Create another customer
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("WrongCustomer"))
                .email(generateUniqueEmail("wrongcustomer"))
                .city("Denver")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        Long wrongCustomerId = customerResponse.jsonPath().getLong("id");

        Response response = doGet("/customers/" + wrongCustomerId + "/orders/" + createdOrderId);

        response.then()
                .statusCode(anyOf(equalTo(403), equalTo(404)));
    }

    // ==================== Get All Orders Tests ====================

    @Test(priority = 30, dependsOnMethods = "testPlaceOrder_Success", description = "Get all orders for customer")
    public void testGetAllOrders_Success() {
        Response response = doGet("/customers/" + customerId + "/orders");

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("$", instanceOf(java.util.List.class))
                .body("[0].customerId", equalTo(customerId.intValue()));
    }

    @Test(priority = 31, description = "Get orders for customer with no orders")
    public void testGetAllOrders_NoOrders() {
        // Create a new customer without orders
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("NoOrdersCust"))
                .email(generateUniqueEmail("noorderscust"))
                .city("Phoenix")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        Long newCustomerId = customerResponse.jsonPath().getLong("id");

        Response response = doGet("/customers/" + newCustomerId + "/orders");

        response.then()
                .statusCode(200)
                .body("$", empty());
    }

    @Test(priority = 32, description = "Get orders for non-existent customer")
    public void testGetAllOrders_CustomerNotFound() {
        Response response = doGet("/customers/99999999/orders");

        response.then()
                .statusCode(404);
    }

    // Getter methods
    public Long getCustomerId() {
        return customerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public Long getCreatedOrderId() {
        return createdOrderId;
    }
}


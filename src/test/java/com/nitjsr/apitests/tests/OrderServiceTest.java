package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.order.CreateOrderRequest;
import com.nitjsr.apitests.models.customer.CustomerRequest;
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
 * API Tests for Order Service (/orders)
 */
public class OrderServiceTest extends BaseTest {

    private Long customerId;
    private Long sellerId;
    private Long productId;
    private Long createdOrderId;

    @BeforeClass
    public void setup() {
        // Create a customer
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("OrderCustomer"))
                .email(generateUniqueEmail("ordercustomer"))
                .city("Chicago")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        if (customerResponse.getStatusCode() == 201) {
            customerId = customerResponse.jsonPath().getLong("id");
        }

        // Create a seller
        SellerRequest sellerRequest = SellerRequest.builder()
                .sellerName(generateUniqueName("OrderSeller"))
                .email(generateUniqueEmail("orderseller"))
                .companyName("Order Test Company")
                .build();

        Response sellerResponse = doPost("/sellers", sellerRequest);
        if (sellerResponse.getStatusCode() == 201) {
            sellerId = sellerResponse.jsonPath().getLong("id");
        }

        // Create a product
        ProductRequest productRequest = ProductRequest.builder()
                .name(generateUniqueName("OrderProduct"))
                .category("Electronics")
                .brand("OrderBrand")
                .price(new BigDecimal("149.99"))
                .availableQuantity(100)
                .inStock(true)
                .build();

        Response productResponse = doPost("/products/", productRequest);
        if (productResponse.getStatusCode() == 200) {
            productId = productResponse.jsonPath().getLong("id");
        }
    }

    // ==================== Create Order Tests ====================

    @Test(priority = 1, description = "Create order successfully")
    public void testCreateOrder_Success() {
        if (customerId == null || sellerId == null || productId == null) {
            throw new RuntimeException("Setup failed - required IDs are null");
        }

        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(2)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("customerId", equalTo(customerId.intValue()))
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("status", notNullValue())
                .body("totalAmount", notNullValue())
                .body("createdAt", notNullValue())
                .body("items", not(empty()))
                .body("items[0].productId", equalTo(productId.intValue()))
                .body("items[0].quantity", equalTo(2));

        createdOrderId = response.jsonPath().getLong("id");
        assertNotNull(createdOrderId, "Order ID should not be null");
    }

    @Test(priority = 2, description = "Create order with multiple items")
    public void testCreateOrder_MultipleItems() {
        // Create another product
        ProductRequest productRequest = ProductRequest.builder()
                .name(generateUniqueName("OrderProduct2"))
                .category("Books")
                .brand("Publisher")
                .price(new BigDecimal("29.99"))
                .availableQuantity(50)
                .inStock(true)
                .build();

        Response productResponse = doPost("/products/", productRequest);
        Long productId2 = productResponse.jsonPath().getLong("id");

        CreateOrderRequest.OrderItemRequest item1 = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        CreateOrderRequest.OrderItemRequest item2 = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId2)
                .quantity(3)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Arrays.asList(item1, item2))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(201)
                .body("items.size()", equalTo(2));
    }

    @Test(priority = 3, description = "Create order with empty items list")
    public void testCreateOrder_EmptyItems() {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Collections.emptyList())
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 4, description = "Create order with null customer ID")
    public void testCreateOrder_NullCustomerId() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(null)
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 5, description = "Create order with null seller ID")
    public void testCreateOrder_NullSellerId() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(null)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 6, description = "Create order with non-existent customer")
    public void testCreateOrder_CustomerNotFound() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(99999999L)
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 7, description = "Create order with non-existent seller")
    public void testCreateOrder_SellerNotFound() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(99999999L)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 8, description = "Create order with non-existent product")
    public void testCreateOrder_ProductNotFound() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(99999999L)
                .quantity(1)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 9, description = "Create order with zero quantity")
    public void testCreateOrder_ZeroQuantity() {
        CreateOrderRequest.OrderItemRequest item = CreateOrderRequest.OrderItemRequest.builder()
                .productId(productId)
                .quantity(0)
                .build();

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(customerId)
                .sellerId(sellerId)
                .items(Collections.singletonList(item))
                .build();

        Response response = doPost("/orders", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Get Order Tests ====================

    @Test(priority = 20, dependsOnMethods = "testCreateOrder_Success", description = "Get order by ID successfully")
    public void testGetOrder_Success() {
        Response response = doGet("/orders/" + createdOrderId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdOrderId.intValue()))
                .body("customerId", equalTo(customerId.intValue()))
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("status", notNullValue())
                .body("totalAmount", notNullValue())
                .body("items", not(empty()));
    }

    @Test(priority = 21, description = "Get order with non-existent ID")
    public void testGetOrder_NotFound() {
        Response response = doGet("/orders/99999999");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 22, description = "Get order with invalid ID format")
    public void testGetOrder_InvalidIdFormat() {
        Response response = doGet("/orders/invalid-id");

        response.then()
                .statusCode(400);
    }

    // ==================== Get Orders by Customer Tests ====================

    @Test(priority = 30, dependsOnMethods = "testCreateOrder_Success", description = "Get orders by customer ID")
    public void testGetOrdersByCustomer_Success() {
        Response response = doGet("/orders?customerId=" + customerId);

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("$", instanceOf(java.util.List.class))
                .body("[0].customerId", equalTo(customerId.intValue()));
    }

    @Test(priority = 31, description = "Get orders for customer with no orders")
    public void testGetOrdersByCustomer_NoOrders() {
        // Create a new customer without orders
        CustomerRequest customerRequest = CustomerRequest.builder()
                .fullName(generateUniqueName("NoOrderCustomer"))
                .email(generateUniqueEmail("noordercustomer"))
                .city("Seattle")
                .build();

        Response customerResponse = doPost("/customers", customerRequest);
        Long newCustomerId = customerResponse.jsonPath().getLong("id");

        Response response = doGet("/orders?customerId=" + newCustomerId);

        response.then()
                .statusCode(200)
                .body("$", empty());
    }

    @Test(priority = 32, description = "Get orders with non-existent customer ID")
    public void testGetOrdersByCustomer_CustomerNotFound() {
        Response response = doGet("/orders?customerId=99999999");

        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        // May return empty list or 404
    }

    @Test(priority = 33, description = "Get orders without customer ID parameter")
    public void testGetOrdersByCustomer_MissingCustomerId() {
        Response response = doGet("/orders");

        response.then()
                .statusCode(400);
    }

    // Getter methods
    public Long getCustomerId() {
        return customerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getCreatedOrderId() {
        return createdOrderId;
    }
}


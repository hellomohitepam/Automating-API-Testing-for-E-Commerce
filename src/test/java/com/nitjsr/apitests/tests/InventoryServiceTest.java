package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.inventory.InventoryItemRequest;
import com.nitjsr.apitests.models.inventory.StockReservationRequest;
import com.nitjsr.apitests.models.product.ProductRequest;
import com.nitjsr.apitests.models.seller.SellerRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Inventory Service (/sellers/{sellerId}/inventory & /inventory)
 */
public class InventoryServiceTest extends BaseTest {

    private Long sellerId;
    private Long productId;

    @BeforeClass
    public void setup() {
        // Create a seller first
        SellerRequest sellerRequest = SellerRequest.builder()
                .sellerName(generateUniqueName("InventorySeller"))
                .email(generateUniqueEmail("inventoryseller"))
                .companyName("Inventory Test Company")
                .build();

        Response sellerResponse = doPost("/sellers", sellerRequest);
        if (sellerResponse.getStatusCode() == 201) {
            sellerId = sellerResponse.jsonPath().getLong("id");
        }

        // Create a product
        ProductRequest productRequest = ProductRequest.builder()
                .name(generateUniqueName("InventoryProduct"))
                .category("Electronics")
                .brand("TestBrand")
                .price(new BigDecimal("199.99"))
                .availableQuantity(100)
                .inStock(true)
                .build();

        Response productResponse = doPost("/products/", productRequest);
        if (productResponse.getStatusCode() == 200) {
            productId = productResponse.jsonPath().getLong("id");
        }
    }

    // ==================== Add Inventory Tests ====================

    @Test(priority = 1, description = "Add inventory to seller successfully")
    public void testAddInventory_Success() {
        if (sellerId == null || productId == null) {
            throw new RuntimeException("Setup failed - sellerId or productId is null");
        }

        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(productId)
                .availableQuantity(50)
                .reorderLevel(10)
                .build();

        Response response = doPost("/sellers/" + sellerId + "/inventory", request);

        response.then()
                .statusCode(201)
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("productId", equalTo(productId.intValue()))
                .body("availableQuantity", equalTo(50))
                .body("reorderLevel", equalTo(10))
                .body("lowStock", notNullValue());
    }

    @Test(priority = 2, description = "Add inventory with zero quantity")
    public void testAddInventory_ZeroQuantity() {
        // Create another product for this test
        ProductRequest productRequest = ProductRequest.builder()
                .name(generateUniqueName("ZeroQtyProduct"))
                .category("Books")
                .brand("Publisher")
                .price(new BigDecimal("29.99"))
                .availableQuantity(0)
                .inStock(false)
                .build();

        Response productResponse = doPost("/products/", productRequest);
        Long newProductId = productResponse.jsonPath().getLong("id");

        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(newProductId)
                .availableQuantity(0)
                .reorderLevel(5)
                .build();

        Response response = doPost("/sellers/" + sellerId + "/inventory", request);

        response.then()
                .statusCode(201)
                .body("availableQuantity", equalTo(0));
    }

    @Test(priority = 3, description = "Add inventory with high reorder level (low stock scenario)")
    public void testAddInventory_LowStock() {
        ProductRequest productRequest = ProductRequest.builder()
                .name(generateUniqueName("LowStockProduct"))
                .category("Electronics")
                .brand("Brand")
                .price(new BigDecimal("99.99"))
                .availableQuantity(5)
                .inStock(true)
                .build();

        Response productResponse = doPost("/products/", productRequest);
        Long newProductId = productResponse.jsonPath().getLong("id");

        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(newProductId)
                .availableQuantity(5)
                .reorderLevel(10)  // Higher than available
                .build();

        Response response = doPost("/sellers/" + sellerId + "/inventory", request);

        response.then()
                .statusCode(201)
                .body("lowStock", equalTo(true));
    }

    @Test(priority = 4, description = "Add inventory to non-existent seller")
    public void testAddInventory_SellerNotFound() {
        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(productId)
                .availableQuantity(50)
                .reorderLevel(10)
                .build();

        Response response = doPost("/sellers/99999999/inventory", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 5, description = "Add inventory with missing product ID")
    public void testAddInventory_MissingProductId() {
        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(null)
                .availableQuantity(50)
                .reorderLevel(10)
                .build();

        Response response = doPost("/sellers/" + sellerId + "/inventory", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Update Inventory Tests ====================

    @Test(priority = 10, dependsOnMethods = "testAddInventory_Success", description = "Update inventory successfully")
    public void testUpdateInventory_Success() {
        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(productId)
                .availableQuantity(75)
                .reorderLevel(15)
                .build();

        Response response = doPut("/sellers/" + sellerId + "/inventory/" + productId, request);

        response.then()
                .statusCode(200)
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("productId", equalTo(productId.intValue()))
                .body("availableQuantity", equalTo(75))
                .body("reorderLevel", equalTo(15));
    }

    @Test(priority = 11, description = "Update inventory for non-existent seller")
    public void testUpdateInventory_SellerNotFound() {
        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(productId)
                .availableQuantity(50)
                .reorderLevel(10)
                .build();

        Response response = doPut("/sellers/99999999/inventory/" + productId, request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 12, description = "Update inventory for non-existent product")
    public void testUpdateInventory_ProductNotFound() {
        InventoryItemRequest request = InventoryItemRequest.builder()
                .productId(99999999L)
                .availableQuantity(50)
                .reorderLevel(10)
                .build();

        Response response = doPut("/sellers/" + sellerId + "/inventory/99999999", request);

        response.then()
                .statusCode(404);
    }

    // ==================== Get Seller Inventory Tests ====================

    @Test(priority = 20, dependsOnMethods = "testAddInventory_Success", description = "Get seller inventory successfully")
    public void testGetSellerInventory_Success() {
        Response response = doGet("/sellers/" + sellerId + "/inventory");

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("$", instanceOf(java.util.List.class))
                .body("[0].sellerId", equalTo(sellerId.intValue()));
    }

    @Test(priority = 21, description = "Get inventory for non-existent seller")
    public void testGetSellerInventory_SellerNotFound() {
        Response response = doGet("/sellers/99999999/inventory");

        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(404)));
        // May return empty list or 404
    }

    // ==================== Get Inventory Summary Tests ====================

    @Test(priority = 30, dependsOnMethods = "testAddInventory_Success", description = "Get inventory summary successfully")
    public void testGetInventorySummary_Success() {
        Response response = doGet("/inventory/products/" + productId + "/summary");

        response.then()
                .statusCode(200)
                .body("productId", equalTo(productId.intValue()))
                .body("availableQuantity", notNullValue())
                .body("inStock", notNullValue());
    }

    @Test(priority = 31, description = "Get inventory summary for non-existent product")
    public void testGetInventorySummary_ProductNotFound() {
        Response response = doGet("/inventory/products/99999999/summary");

        response.then()
                .statusCode(404);
    }

    // ==================== Reserve Stock Tests ====================

    @Test(priority = 40, dependsOnMethods = "testUpdateInventory_Success", description = "Reserve stock successfully")
    public void testReserveStock_Success() {
        StockReservationRequest request = StockReservationRequest.builder()
                .sellerId(sellerId)
                .productId(productId)
                .quantity(5)
                .build();

        Response response = doPost("/inventory/reservations", request);

        response.then()
                .statusCode(200)
                .body("sellerId", equalTo(sellerId.intValue()))
                .body("productId", equalTo(productId.intValue()))
                .body("reservedQuantity", equalTo(5))
                .body("remainingQuantity", notNullValue());
    }

    @Test(priority = 41, description = "Reserve stock with invalid quantity")
    public void testReserveStock_InvalidQuantity() {
        StockReservationRequest request = StockReservationRequest.builder()
                .sellerId(sellerId)
                .productId(productId)
                .quantity(0)
                .build();

        Response response = doPost("/inventory/reservations", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 42, description = "Reserve stock exceeding available quantity")
    public void testReserveStock_ExceedsAvailable() {
        StockReservationRequest request = StockReservationRequest.builder()
                .sellerId(sellerId)
                .productId(productId)
                .quantity(10000)  // More than available
                .build();

        Response response = doPost("/inventory/reservations", request);

        response.then()
                .statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test(priority = 43, description = "Reserve stock for non-existent product")
    public void testReserveStock_ProductNotFound() {
        StockReservationRequest request = StockReservationRequest.builder()
                .sellerId(sellerId)
                .productId(99999999L)
                .quantity(5)
                .build();

        Response response = doPost("/inventory/reservations", request);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 44, description = "Reserve stock with missing seller ID")
    public void testReserveStock_MissingSellerId() {
        StockReservationRequest request = StockReservationRequest.builder()
                .sellerId(null)
                .productId(productId)
                .quantity(5)
                .build();

        Response response = doPost("/inventory/reservations", request);

        response.then()
                .statusCode(400);
    }

    // Getter methods
    public Long getSellerId() {
        return sellerId;
    }

    public Long getProductId() {
        return productId;
    }
}


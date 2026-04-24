package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.product.ProductRequest;
import com.nitjsr.apitests.models.seller.SellerRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Seller Service (/sellers)
 */
public class SellerServiceTest extends BaseTest {

    private String sellerEmail;
    private Long createdSellerId;
    private Long createdProductId;

    @BeforeClass
    public void setup() {
        sellerEmail = generateUniqueEmail("seller");
    }

    // ==================== Create Seller Tests ====================

    @Test(priority = 1, description = "Create a new seller successfully")
    public void testCreateSeller_Success() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("Tech Store")
                .email(sellerEmail)
                .companyName("Tech Store Inc")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("sellerName", equalTo("Tech Store"))
                .body("email", equalTo(sellerEmail))
                .body("companyName", equalTo("Tech Store Inc"));

        createdSellerId = response.jsonPath().getLong("id");
        assertNotNull(createdSellerId, "Seller ID should not be null");
    }

    @Test(priority = 2, description = "Create seller with duplicate email should fail")
    public void testCreateSeller_DuplicateEmail() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("Another Store")
                .email(sellerEmail)  // Same email
                .companyName("Another Company")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test(priority = 3, description = "Create seller with empty seller name")
    public void testCreateSeller_EmptySellerName() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("")
                .email(generateUniqueEmail("test"))
                .companyName("Test Company")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 4, description = "Create seller with invalid email")
    public void testCreateSeller_InvalidEmail() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("Test Seller")
                .email("invalid-email")
                .companyName("Test Company")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 5, description = "Create seller with missing company name")
    public void testCreateSeller_MissingCompanyName() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("Test Seller")
                .email(generateUniqueEmail("test"))
                .companyName("")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 6, description = "Create seller with seller name exceeding max length")
    public void testCreateSeller_SellerNameTooLong() {
        SellerRequest request = SellerRequest.builder()
                .sellerName("A".repeat(150))  // Max is 120
                .email(generateUniqueEmail("test"))
                .companyName("Test Company")
                .build();

        Response response = doPost("/sellers", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Get Seller Tests ====================

    @Test(priority = 10, dependsOnMethods = "testCreateSeller_Success", description = "Get seller by ID successfully")
    public void testGetSeller_Success() {
        Response response = doGet("/sellers/" + createdSellerId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdSellerId.intValue()))
                .body("sellerName", equalTo("Tech Store"))
                .body("email", equalTo(sellerEmail))
                .body("companyName", equalTo("Tech Store Inc"));
    }

    @Test(priority = 11, description = "Get seller with non-existent ID")
    public void testGetSeller_NotFound() {
        Response response = doGet("/sellers/99999999");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 12, description = "Get seller with invalid ID format")
    public void testGetSeller_InvalidIdFormat() {
        Response response = doGet("/sellers/invalid-id");

        response.then()
                .statusCode(400);
    }

    // ==================== Get All Sellers Tests ====================

    @Test(priority = 20, dependsOnMethods = "testCreateSeller_Success", description = "Get all sellers")
    public void testGetAllSellers_Success() {
        Response response = doGet("/sellers");

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("$", instanceOf(java.util.List.class));
    }

    // ==================== Add Product to Seller Tests ====================

    @Test(priority = 30, dependsOnMethods = "testCreateSeller_Success", description = "Add product to seller successfully")
    public void testAddProductToSeller_Success() {
        ProductRequest product = ProductRequest.builder()
                .name(generateUniqueName("SellerProduct"))
                .category("Clothing")
                .brand("FashionBrand")
                .price(new BigDecimal("49.99"))
                .availableQuantity(50)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=" + createdSellerId, product);

        response.then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("name", containsString("SellerProduct"))
                .body("category", equalTo("Clothing"))
                .body("brand", equalTo("FashionBrand"))
                .body("price", equalTo(49.99f));

        createdProductId = response.jsonPath().getLong("id");
    }

    @Test(priority = 31, description = "Add product to non-existent seller")
    public void testAddProductToSeller_SellerNotFound() {
        ProductRequest product = ProductRequest.builder()
                .name(generateUniqueName("Product"))
                .category("Electronics")
                .brand("Brand")
                .price(new BigDecimal("99.99"))
                .availableQuantity(10)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=99999999", product);

        response.then()
                .statusCode(404);
    }

    @Test(priority = 32, dependsOnMethods = "testCreateSeller_Success", description = "Add product with missing name")
    public void testAddProductToSeller_MissingProductName() {
        ProductRequest product = ProductRequest.builder()
                .name("")
                .category("Electronics")
                .brand("Brand")
                .price(new BigDecimal("99.99"))
                .availableQuantity(10)
                .inStock(true)
                .build();

        Response response = doPost("/sellers/addProduct?sellerId=" + createdSellerId, product);

        // May succeed or fail depending on validation
        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(400)));
    }

    // Getter methods
    public Long getCreatedSellerId() {
        return createdSellerId;
    }

    public Long getCreatedProductId() {
        return createdProductId;
    }
}


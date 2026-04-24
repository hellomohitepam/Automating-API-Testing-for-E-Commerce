package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.product.ProductRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Product Service (/products)
 */
public class ProductServiceTest extends BaseTest {

    private Long createdProductId;
    private String productName;

    @BeforeClass
    public void setup() {
        productName = generateUniqueName("Product");
    }

    // ==================== Create Product Tests ====================

    @Test(priority = 1, description = "Create a new product successfully")
    public void testCreateProduct_Success() {
        ProductRequest request = ProductRequest.builder()
                .name(productName)
                .category("Electronics")
                .brand("TechBrand")
                .price(new BigDecimal("299.99"))
                .availableQuantity(100)
                .inStock(true)
                .build();

        Response response = doPost("/products/", request);

        response.then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("name", equalTo(productName))
                .body("category", equalTo("Electronics"))
                .body("brand", equalTo("TechBrand"))
                .body("price", equalTo(299.99f))
                .body("availableQuantity", equalTo(100))
                .body("inStock", equalTo(true));

        createdProductId = response.jsonPath().getLong("id");
        assertNotNull(createdProductId, "Product ID should not be null");
    }

    @Test(priority = 2, description = "Create product with zero quantity")
    public void testCreateProduct_ZeroQuantity() {
        ProductRequest request = ProductRequest.builder()
                .name(generateUniqueName("Product"))
                .category("Books")
                .brand("Publisher")
                .price(new BigDecimal("19.99"))
                .availableQuantity(0)
                .inStock(false)
                .build();

        Response response = doPost("/products/", request);

        response.then()
                .statusCode(200)
                .body("availableQuantity", equalTo(0))
                .body("inStock", equalTo(false));
    }

    @Test(priority = 3, description = "Create product with high price")
    public void testCreateProduct_HighPrice() {
        ProductRequest request = ProductRequest.builder()
                .name(generateUniqueName("LuxuryProduct"))
                .category("Luxury")
                .brand("LuxuryBrand")
                .price(new BigDecimal("9999.99"))
                .availableQuantity(5)
                .inStock(true)
                .build();

        Response response = doPost("/products/", request);

        response.then()
                .statusCode(200)
                .body("price", equalTo(9999.99f));
    }

    // ==================== Get Product Tests ====================

    @Test(priority = 10, dependsOnMethods = "testCreateProduct_Success", description = "Get product by ID successfully")
    public void testGetProduct_Success() {
        Response response = doGet("/products/" + createdProductId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdProductId.intValue()))
                .body("name", equalTo(productName))
                .body("category", equalTo("Electronics"))
                .body("brand", equalTo("TechBrand"))
                .body("price", notNullValue())
                .body("availableQuantity", notNullValue())
                .body("inStock", notNullValue());
    }

    @Test(priority = 11, description = "Get product with non-existent ID")
    public void testGetProduct_NotFound() {
        Response response = doGet("/products/99999999");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 12, description = "Get product with invalid ID format")
    public void testGetProduct_InvalidIdFormat() {
        Response response = doGet("/products/invalid-id");

        response.then()
                .statusCode(400);
    }

    // ==================== Get Catalog Product (Internal) Tests ====================

    @Test(priority = 20, dependsOnMethods = "testCreateProduct_Success", description = "Get catalog product for internal use")
    public void testGetCatalogProduct_Success() {
        Response response = doGet("/products/internal/" + createdProductId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdProductId.intValue()))
                .body("name", equalTo(productName))
                .body("category", equalTo("Electronics"))
                .body("brand", equalTo("TechBrand"))
                .body("price", notNullValue());
    }

    @Test(priority = 21, description = "Get catalog product with non-existent ID")
    public void testGetCatalogProduct_NotFound() {
        Response response = doGet("/products/internal/99999999");

        response.then()
                .statusCode(404);
    }

    // ==================== Search Products Tests ====================

    @Test(priority = 30, dependsOnMethods = "testCreateProduct_Success", description = "Search products with query")
    public void testSearchProducts_WithQuery() {
        Response response = doGet("/products/search?query=" + productName.substring(0, 7));

        response.then()
                .statusCode(200)
                .body("totalResults", greaterThanOrEqualTo(0))
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 31, description = "Search products without any filters")
    public void testSearchProducts_NoFilters() {
        Response response = doGet("/products/search");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 32, dependsOnMethods = "testCreateProduct_Success", description = "Search products by category")
    public void testSearchProducts_ByCategory() {
        Response response = doGet("/products/search?category=Electronics");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 33, dependsOnMethods = "testCreateProduct_Success", description = "Search products by brand")
    public void testSearchProducts_ByBrand() {
        Response response = doGet("/products/search?brand=TechBrand");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 34, description = "Search products by price range")
    public void testSearchProducts_ByPriceRange() {
        Response response = doGet("/products/search?minPrice=100&maxPrice=500");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 35, description = "Search products in stock only")
    public void testSearchProducts_InStockOnly() {
        Response response = doGet("/products/search?inStock=true");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 36, description = "Search products with multiple filters")
    public void testSearchProducts_MultipleFilters() {
        Response response = doGet("/products/search?category=Electronics&minPrice=100&maxPrice=1000&inStock=true");

        response.then()
                .statusCode(200)
                .body("products", instanceOf(java.util.List.class));
    }

    @Test(priority = 37, description = "Search products with non-matching query")
    public void testSearchProducts_NoMatch() {
        Response response = doGet("/products/search?query=ZZZNONEXISTENTPRODUCT");

        response.then()
                .statusCode(200)
                .body("totalResults", equalTo(0))
                .body("products", empty());
    }

    // Getter for product ID
    public Long getCreatedProductId() {
        return createdProductId;
    }
}


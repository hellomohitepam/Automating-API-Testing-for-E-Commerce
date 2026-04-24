package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.customer.CustomerRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Customer Service (/customers)
 */
public class CustomerServiceTest extends BaseTest {

    private String customerEmail;
    private Long createdCustomerId;

    @BeforeClass
    public void setup() {
        customerEmail = generateUniqueEmail("customer");
    }

    // ==================== Create Customer Tests ====================

    @Test(priority = 1, description = "Create a new customer successfully")
    public void testCreateCustomer_Success() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("John Doe")
                .email(customerEmail)
                .city("Los Angeles")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("fullName", equalTo("John Doe"))
                .body("email", equalTo(customerEmail))
                .body("city", equalTo("Los Angeles"));

        createdCustomerId = response.jsonPath().getLong("id");
        assertNotNull(createdCustomerId, "Customer ID should not be null");
    }

    @Test(priority = 2, description = "Create customer with duplicate email should fail")
    public void testCreateCustomer_DuplicateEmail() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("Jane Doe")
                .email(customerEmail)  // Same email as before
                .city("Chicago")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test(priority = 3, description = "Create customer with empty full name")
    public void testCreateCustomer_EmptyFullName() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("")
                .email(generateUniqueEmail("test"))
                .city("Miami")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 4, description = "Create customer with invalid email format")
    public void testCreateCustomer_InvalidEmail() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("Test User")
                .email("not-an-email")
                .city("Seattle")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 5, description = "Create customer with missing city")
    public void testCreateCustomer_MissingCity() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("Test User")
                .email(generateUniqueEmail("test"))
                .city("")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 6, description = "Create customer with full name exceeding max length")
    public void testCreateCustomer_FullNameTooLong() {
        CustomerRequest request = CustomerRequest.builder()
                .fullName("A".repeat(150))  // Max is 120
                .email(generateUniqueEmail("test"))
                .city("Boston")
                .build();

        Response response = doPost("/customers", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Get Customer Tests ====================

    @Test(priority = 10, dependsOnMethods = "testCreateCustomer_Success", description = "Get customer by ID successfully")
    public void testGetCustomer_Success() {
        Response response = doGet("/customers/" + createdCustomerId);

        response.then()
                .statusCode(200)
                .body("id", equalTo(createdCustomerId.intValue()))
                .body("fullName", equalTo("John Doe"))
                .body("email", equalTo(customerEmail))
                .body("city", equalTo("Los Angeles"));
    }

    @Test(priority = 11, description = "Get customer with non-existent ID")
    public void testGetCustomer_NotFound() {
        Response response = doGet("/customers/99999999");

        response.then()
                .statusCode(404);
    }

    @Test(priority = 12, description = "Get customer with invalid ID format")
    public void testGetCustomer_InvalidIdFormat() {
        Response response = doGet("/customers/invalid-id");

        response.then()
                .statusCode(400);
    }

    // ==================== Search Customers Tests ====================

    @Test(priority = 20, dependsOnMethods = "testCreateCustomer_Success", description = "Search customers with keyword")
    public void testSearchCustomers_WithKeyword() {
        Response response = doGet("/customers?keyword=John");

        response.then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].fullName", containsString("John"));
    }

    @Test(priority = 21, description = "Search customers without keyword returns all")
    public void testSearchCustomers_NoKeyword() {
        Response response = doGet("/customers");

        response.then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class));
    }

    @Test(priority = 22, description = "Search customers with non-matching keyword")
    public void testSearchCustomers_NoMatch() {
        Response response = doGet("/customers?keyword=ZZZNONEXISTENT");

        response.then()
                .statusCode(200)
                .body("$", empty());
    }

    @Test(priority = 23, dependsOnMethods = "testCreateCustomer_Success", description = "Search customers by email")
    public void testSearchCustomers_ByEmail() {
        Response response = doGet("/customers?keyword=" + customerEmail.split("@")[0]);

        response.then()
                .statusCode(200);
    }

    @Test(priority = 24, dependsOnMethods = "testCreateCustomer_Success", description = "Search customers by city")
    public void testSearchCustomers_ByCity() {
        Response response = doGet("/customers?keyword=Los Angeles");

        response.then()
                .statusCode(200);
    }

    // Getter for created customer ID
    public Long getCreatedCustomerId() {
        return createdCustomerId;
    }
}


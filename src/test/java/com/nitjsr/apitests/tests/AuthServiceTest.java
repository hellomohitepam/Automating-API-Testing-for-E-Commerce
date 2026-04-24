package com.nitjsr.apitests.tests;

import com.nitjsr.apitests.base.BaseTest;
import com.nitjsr.apitests.models.auth.AuthResponse;
import com.nitjsr.apitests.models.auth.CustomerRegistrationRequest;
import com.nitjsr.apitests.models.auth.LoginRequest;
import com.nitjsr.apitests.models.auth.SellerRegistrationRequest;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API Tests for Authentication Service (/auth)
 */
public class AuthServiceTest extends BaseTest {

    private String customerEmail;
    private String sellerEmail;
    private String testPassword = "Test@123456";
    private String customerToken;
    private String sellerToken;

    @BeforeClass
    public void setup() {
        customerEmail = generateUniqueEmail("customer");
        sellerEmail = generateUniqueEmail("seller");
    }

    // ==================== Customer Registration Tests ====================

    @Test(priority = 1, description = "Register a new customer successfully")
    public void testRegisterCustomer_Success() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("Test Customer")
                .email(customerEmail)
                .city("New York")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(customerEmail))
                .body("role", equalTo("CUSTOMER"))
                .body("profileId", notNullValue());

        customerToken = response.jsonPath().getString("token");
        assertNotNull(customerToken, "Token should not be null");
    }

    @Test(priority = 2, description = "Register customer with existing email should fail")
    public void testRegisterCustomer_DuplicateEmail() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("Another Customer")
                .email(customerEmail)  // Using same email
                .city("Boston")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test(priority = 3, description = "Register customer with invalid email format")
    public void testRegisterCustomer_InvalidEmail() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("Test Customer")
                .email("invalid-email")
                .city("New York")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 4, description = "Register customer with empty full name")
    public void testRegisterCustomer_EmptyFullName() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("")
                .email(generateUniqueEmail("test"))
                .city("New York")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(400);
    }

    @Test(priority = 5, description = "Register customer with short password")
    public void testRegisterCustomer_ShortPassword() {
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .fullName("Test Customer")
                .email(generateUniqueEmail("test"))
                .city("New York")
                .password("123")  // Less than 6 characters
                .build();

        Response response = doPost("/auth/register/customer", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Seller Registration Tests ====================

    @Test(priority = 10, description = "Register a new seller successfully")
    public void testRegisterSeller_Success() {
        SellerRegistrationRequest request = SellerRegistrationRequest.builder()
                .sellerName("Test Seller")
                .email(sellerEmail)
                .companyName("Test Company Inc")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/seller", request);

        response.then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(sellerEmail))
                .body("role", equalTo("SELLER"))
                .body("profileId", notNullValue());

        sellerToken = response.jsonPath().getString("token");
        assertNotNull(sellerToken, "Token should not be null");
    }

    @Test(priority = 11, description = "Register seller with existing email should fail")
    public void testRegisterSeller_DuplicateEmail() {
        SellerRegistrationRequest request = SellerRegistrationRequest.builder()
                .sellerName("Another Seller")
                .email(sellerEmail)  // Using same email
                .companyName("Another Company")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/seller", request);

        response.then()
                .statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test(priority = 12, description = "Register seller with missing company name")
    public void testRegisterSeller_MissingCompanyName() {
        SellerRegistrationRequest request = SellerRegistrationRequest.builder()
                .sellerName("Test Seller")
                .email(generateUniqueEmail("seller"))
                .companyName("")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/register/seller", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Login Tests ====================

    @Test(priority = 20, dependsOnMethods = "testRegisterCustomer_Success", description = "Customer login with valid credentials")
    public void testLogin_CustomerSuccess() {
        LoginRequest request = LoginRequest.builder()
                .email(customerEmail)
                .password(testPassword)
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(customerEmail))
                .body("role", equalTo("CUSTOMER"));

        customerToken = response.jsonPath().getString("token");
    }

    @Test(priority = 21, dependsOnMethods = "testRegisterSeller_Success", description = "Seller login with valid credentials")
    public void testLogin_SellerSuccess() {
        LoginRequest request = LoginRequest.builder()
                .email(sellerEmail)
                .password(testPassword)
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(sellerEmail))
                .body("role", equalTo("SELLER"));

        sellerToken = response.jsonPath().getString("token");
    }

    @Test(priority = 22, description = "Login with invalid password")
    public void testLogin_InvalidPassword() {
        LoginRequest request = LoginRequest.builder()
                .email(customerEmail)
                .password("wrongpassword")
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(401);
    }

    @Test(priority = 23, description = "Login with non-existent email")
    public void testLogin_NonExistentUser() {
        LoginRequest request = LoginRequest.builder()
                .email("nonexistent@test.com")
                .password(testPassword)
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(anyOf(equalTo(401), equalTo(404)));
    }

    @Test(priority = 24, description = "Login with empty credentials")
    public void testLogin_EmptyCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email("")
                .password("")
                .build();

        Response response = doPost("/auth/login", request);

        response.then()
                .statusCode(400);
    }

    // ==================== Get Current User Tests ====================

    @Test(priority = 30, dependsOnMethods = "testLogin_CustomerSuccess", description = "Get current user profile with valid token")
    public void testGetMe_Success() {
        Response response = doGetWithAuth("/auth/me", customerToken);

        response.then()
                .statusCode(200)
                .body("email", equalTo(customerEmail))
                .body("role", equalTo("CUSTOMER"))
                .body("profileId", notNullValue());
    }

    @Test(priority = 31, description = "Get current user profile without token")
    public void testGetMe_NoToken() {
        Response response = doGet("/auth/me");

        response.then()
                .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    @Test(priority = 32, description = "Get current user profile with invalid token")
    public void testGetMe_InvalidToken() {
        Response response = doGetWithAuth("/auth/me", "invalid.token.here");

        response.then()
                .statusCode(anyOf(equalTo(401), equalTo(403)));
    }

    // Getter methods for other tests to use
    public String getCustomerToken() {
        return customerToken;
    }

    public String getSellerToken() {
        return sellerToken;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getSellerEmail() {
        return sellerEmail;
    }
}
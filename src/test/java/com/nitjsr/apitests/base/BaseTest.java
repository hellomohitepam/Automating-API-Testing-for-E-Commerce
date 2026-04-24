package com.nitjsr.apitests.base;

import com.nitjsr.apitests.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import static io.restassured.RestAssured.given;

/**
 * Base test class that all test classes should extend
 */
public abstract class BaseTest {

    protected RequestSpecification requestSpec;
    protected static String authToken;

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        TestConfig.initRestAssured();
        RestAssured.useRelaxedHTTPSValidation();
    }

    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        requestSpec = TestConfig.getRequestSpec();
    }

    /**
     * Helper method to perform GET request
     */
    protected Response doGet(String endpoint) {
        return given()
                .spec(requestSpec)
                .when()
                .get(endpoint);
    }

    /**
     * Helper method to perform GET request with auth
     */
    protected Response doGetWithAuth(String endpoint, String token) {
        return given()
                .spec(TestConfig.getAuthenticatedRequestSpec(token))
                .when()
                .get(endpoint);
    }

    /**
     * Helper method to perform POST request
     */
    protected Response doPost(String endpoint, Object body) {
        return given()
                .spec(requestSpec)
                .body(body)
                .when()
                .post(endpoint);
    }

    /**
     * Helper method to perform POST request with auth
     */
    protected Response doPostWithAuth(String endpoint, Object body, String token) {
        return given()
                .spec(TestConfig.getAuthenticatedRequestSpec(token))
                .body(body)
                .when()
                .post(endpoint);
    }

    /**
     * Helper method to perform PUT request
     */
    protected Response doPut(String endpoint, Object body) {
        return given()
                .spec(requestSpec)
                .body(body)
                .when()
                .put(endpoint);
    }

    /**
     * Helper method to perform PUT request with auth
     */
    protected Response doPutWithAuth(String endpoint, Object body, String token) {
        return given()
                .spec(TestConfig.getAuthenticatedRequestSpec(token))
                .body(body)
                .when()
                .put(endpoint);
    }

    /**
     * Helper method to perform DELETE request
     */
    protected Response doDelete(String endpoint) {
        return given()
                .spec(requestSpec)
                .when()
                .delete(endpoint);
    }

    /**
     * Helper method to perform DELETE request with auth
     */
    protected Response doDeleteWithAuth(String endpoint, String token) {
        return given()
                .spec(TestConfig.getAuthenticatedRequestSpec(token))
                .when()
                .delete(endpoint);
    }

    /**
     * Generate unique email for testing
     */
    protected String generateUniqueEmail(String prefix) {
        return prefix + System.currentTimeMillis() + "@test.com";
    }

    /**
     * Generate unique name for testing
     */
    protected String generateUniqueName(String prefix) {
        return prefix + "_" + System.currentTimeMillis();
    }
}


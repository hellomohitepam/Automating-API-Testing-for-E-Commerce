package com.nitjsr.apitests.models.auth;

public class CustomerRegistrationRequest {
    private String fullName;
    private String email;
    private String city;
    private String password;

    public CustomerRegistrationRequest() {}

    public CustomerRegistrationRequest(String fullName, String email, String city, String password) {
        this.fullName = fullName;
        this.email = email;
        this.city = city;
        this.password = password;
    }

    // Static builder method for easy construction
    public static CustomerRegistrationRequest create(String fullName, String email, String city, String password) {
        return new CustomerRegistrationRequest(fullName, email, city, password);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fullName;
        private String email;
        private String city;
        private String password;

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public CustomerRegistrationRequest build() {
            return new CustomerRegistrationRequest(fullName, email, city, password);
        }
    }

    // Getters and Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

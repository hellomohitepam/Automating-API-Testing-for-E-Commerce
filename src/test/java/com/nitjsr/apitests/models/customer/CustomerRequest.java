package com.nitjsr.apitests.models.customer;

public class CustomerRequest {
    private String fullName;
    private String email;
    private String city;

    public CustomerRequest() {}

    public CustomerRequest(String fullName, String email, String city) {
        this.fullName = fullName;
        this.email = email;
        this.city = city;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String fullName;
        private String email;
        private String city;

        public Builder fullName(String fullName) { this.fullName = fullName; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder city(String city) { this.city = city; return this; }
        public CustomerRequest build() { return new CustomerRequest(fullName, email, city); }
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}

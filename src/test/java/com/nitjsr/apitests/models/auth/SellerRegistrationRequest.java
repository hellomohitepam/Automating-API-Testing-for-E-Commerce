package com.nitjsr.apitests.models.auth;

public class SellerRegistrationRequest {
    private String sellerName;
    private String email;
    private String companyName;
    private String password;

    public SellerRegistrationRequest() {}

    public SellerRegistrationRequest(String sellerName, String email, String companyName, String password) {
        this.sellerName = sellerName;
        this.email = email;
        this.companyName = companyName;
        this.password = password;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String sellerName;
        private String email;
        private String companyName;
        private String password;

        public Builder sellerName(String sellerName) { this.sellerName = sellerName; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder companyName(String companyName) { this.companyName = companyName; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public SellerRegistrationRequest build() { return new SellerRegistrationRequest(sellerName, email, companyName, password); }
    }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

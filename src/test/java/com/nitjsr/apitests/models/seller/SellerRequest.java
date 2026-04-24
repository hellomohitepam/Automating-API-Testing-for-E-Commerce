package com.nitjsr.apitests.models.seller;

public class SellerRequest {
    private String sellerName;
    private String email;
    private String companyName;

    public SellerRequest() {}

    public SellerRequest(String sellerName, String email, String companyName) {
        this.sellerName = sellerName;
        this.email = email;
        this.companyName = companyName;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String sellerName;
        private String email;
        private String companyName;

        public Builder sellerName(String sellerName) { this.sellerName = sellerName; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder companyName(String companyName) { this.companyName = companyName; return this; }
        public SellerRequest build() { return new SellerRequest(sellerName, email, companyName); }
    }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}

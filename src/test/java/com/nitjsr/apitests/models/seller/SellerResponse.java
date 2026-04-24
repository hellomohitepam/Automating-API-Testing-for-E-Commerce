package com.nitjsr.apitests.models.seller;

public class SellerResponse {
    private Long id;
    private String sellerName;
    private String email;
    private String companyName;

    public SellerResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}

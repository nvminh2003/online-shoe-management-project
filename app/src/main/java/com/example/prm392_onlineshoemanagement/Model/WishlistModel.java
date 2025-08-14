package com.example.prm392_onlineshoemanagement.Model;

import java.io.Serializable;

public class WishlistModel implements Serializable {
    private int productId;
    private String userId;

    public WishlistModel() {}

    public WishlistModel(int productId, String userId) {
        this.productId = productId;
        this.userId = userId;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
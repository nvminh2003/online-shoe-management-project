package com.example.prm392_onlineshoemanagement.Model;

import java.io.Serializable;

public class CartModel implements Serializable {
    private int ProductSizeColorId;
    private String userId;
    private int quantity;

    public CartModel() {
    }

    public CartModel(int productSizeColorId, String userId, int quantity) {
        ProductSizeColorId = productSizeColorId;
        this.userId = userId;
        this.quantity = quantity;
    }

    public int getProductSizeColorId() {
        return ProductSizeColorId;
    }

    public void setProductSizeColorId(int productSizeColorId) {
        ProductSizeColorId = productSizeColorId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}


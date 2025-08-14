package com.example.prm392_onlineshoemanagement.Model;

import java.io.Serializable;

public class OrderDetailModel implements Serializable {
    private String orderId;
    private int productsizeColorId;
    private double price;
    private int quantity;

    public OrderDetailModel() {}

    public OrderDetailModel(String orderId, int productsizeColorId, double price, int quantity) {
        this.orderId = orderId;
        this.productsizeColorId = productsizeColorId;
        this.price = price;
        this.quantity = quantity;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public int getProductsizeColorId() {
        return productsizeColorId;
    }

    public void setProductsizeColorId(int productsizeColorId) {
        this.productsizeColorId = productsizeColorId;
    }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
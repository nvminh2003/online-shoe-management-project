package com.example.prm392_onlineshoemanagement.Model;

public class OrderModel {
    private String orderId;
    private String address;
    private String name;
    private String orderDate;
    private String phone;
    private String status;
    private double total;
    private String userId;

    public OrderModel() {
    }

    public OrderModel(String orderId, String address, String name, String orderDate, String phone, String status, double total, String userId) {
        this.orderId = orderId;
        this.address = address;
        this.name = name;
        this.orderDate = orderDate;
        this.phone = phone;
        this.status = status;
        this.total = total;
        this.userId = userId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}

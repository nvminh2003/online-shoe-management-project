package com.example.prm392_onlineshoemanagement.Model;

public class Review {
    private String userId;
    private int productId;
    private String orderDetailId;
    private float rating;
    private String comment;
    private long timestamp;

    public Review() {
    } // Constructor mặc định cần cho Firebase

    public Review(String userId, int productId, String orderDetailId, float rating, String comment, long timestamp) {
        this.userId = userId;
        this.productId = productId;
        this.orderDetailId = orderDetailId;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getOrderDetailId() {
        return orderDetailId;
    }

    public void setOrderDetailId(String orderDetailId) {
        this.orderDetailId = orderDetailId;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}


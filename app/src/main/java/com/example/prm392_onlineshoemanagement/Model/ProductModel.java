package com.example.prm392_onlineshoemanagement.Model;

import java.io.Serializable;
import java.util.ArrayList;

public class ProductModel implements Serializable {
    private int id;
    private int categoryId;
    private String title;
    private String description;
    private ArrayList<String> picUrl;
    private double price;
    private double rating;
    private  boolean isDelete;

    public ProductModel(boolean isDelete, double rating, double price, ArrayList<String> picUrl, String description, String title, int categoryId, int id) {
        this.isDelete = isDelete;
        this.rating = rating;
        this.price = price;
        this.picUrl = picUrl;
        this.description = description;
        this.title = title;
        this.categoryId = categoryId;
        this.id = id;
    }

    public boolean isDelete() {
        return isDelete;
    }

    public void setDelete(boolean delete) {
        isDelete = delete;
    }

    public ProductModel() {
        this.isDelete = true;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public ArrayList<String> getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(ArrayList<String> picUrl) {
        this.picUrl = picUrl;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
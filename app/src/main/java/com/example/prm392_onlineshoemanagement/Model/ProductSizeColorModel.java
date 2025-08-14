package com.example.prm392_onlineshoemanagement.Model;

public class ProductSizeColorModel {
    private int id;
    private int productId;
    private int sizeId;
    private  int colorId;
    private int quantity;
    private  boolean isDelete;



    public ProductSizeColorModel() {
        this.isDelete = true;
    }

    public ProductSizeColorModel(int id, int productId, int sizeId, int colorId, int quantity) {
        this.id = id;
        this.productId = productId;
        this.sizeId = sizeId;
        this.colorId = colorId;
        this.quantity = quantity;
        this.isDelete = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getSizeId() {
        return sizeId;
    }

    public void setSizeId(int sizeId) {
        this.sizeId = sizeId;
    }

    public int getColorId() {
        return colorId;
    }

    public void setColorId(int colorId) {
        this.colorId = colorId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public boolean isDelete() {
        return isDelete;
    }

    public void setDelete(boolean delete) {
        isDelete = delete;
    }
}

package com.example.prm392_onlineshoemanagement.Model;

public class SizeModel {
    private int id;
    private int value;

    public SizeModel(int value, int id) {
        this.value = value;
        this.id = id;
    }

    public SizeModel() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}


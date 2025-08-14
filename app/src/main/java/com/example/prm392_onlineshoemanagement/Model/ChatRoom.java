package com.example.prm392_onlineshoemanagement.Model;

public class ChatRoom {
    private String userId;
    private String name;

    public ChatRoom(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }
}

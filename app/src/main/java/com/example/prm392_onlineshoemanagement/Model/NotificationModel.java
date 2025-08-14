package com.example.prm392_onlineshoemanagement.Model;

public class NotificationModel {
    private int id;
    private String title;
    private String message;
    private long timestamp;    // New field for timestamp
    private String imageUrl;   // New field for image URL

    // Constructor with timestamp and imageUrl
    public NotificationModel(int id, String title, String message, long timestamp, String imageUrl) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.imageUrl = imageUrl;
    }

    // Default constructor
    public NotificationModel() {}

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Override toString() method to include new fields
    @Override
    public String toString() {
        return "NotificationModel{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", imageUrl='" + imageUrl + '\'' +
                '}';
    }
}

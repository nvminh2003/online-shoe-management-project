package com.example.prm392_onlineshoemanagement.Model;

public class ChatMessageModel {
    private String userId; // ID của người gửi tin nhắn (người dùng)
    private String adminId; // ID của admin trong cuộc trò chuyện
    private boolean sentByUser; // Kiểm tra xem tin nhắn này là của người dùng hay admin
    private String message;
    private long timestamp;
    private String deviceId;

    public ChatMessageModel() {
    }

    public ChatMessageModel(String currentUserId, String chatUserId, String messageText, long timestamp) {
        this.userId = currentUserId;
        this.adminId = chatUserId;
        this.message = messageText;
        this.timestamp = timestamp;
        this.sentByUser = true;
    }
    public ChatMessageModel(String userId, String adminId, boolean sentByUser, String message, long timestamp, String deviceId) {
        this.userId = userId;
        this.adminId = adminId;
        this.sentByUser = sentByUser;
        this.message = message;
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public boolean isSentByUser() {
        return sentByUser;
    }

    public void setSentByUser(boolean sentByUser) {
        this.sentByUser = sentByUser;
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

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    @Override
    public String toString() {
        return "ChatMessageModel{" +
                "userId='" + userId + '\'' +
                ", adminId='" + adminId + '\'' +
                ", sentByUser=" + sentByUser +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", deviceId='" + deviceId + '\'' +
                '}';
    }
}

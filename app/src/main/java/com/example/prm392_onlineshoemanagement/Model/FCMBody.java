package com.example.prm392_onlineshoemanagement.Model;

import java.util.Map;

public class FCMBody {
    public String to;
    public Map<String, String> notification;

    public FCMBody(String to, String title, String body) {
        this.to = to;
        this.notification = Map.of(
                "title", title,
                "body", body
        );
    }
}

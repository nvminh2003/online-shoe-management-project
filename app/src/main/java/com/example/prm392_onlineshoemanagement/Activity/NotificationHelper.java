package com.example.prm392_onlineshoemanagement.Activity;

import android.util.Log;

import com.example.prm392_onlineshoemanagement.Model.NotificationModel;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.IOException;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Callback;

public class NotificationHelper {
    private static final String SERVER_KEY = "BObiPYYrV4iQwTnTKNTfaa4TQqh0X0RDHik44T72c3paoqopapFhptcm6sooIrarFcYb2AjRyjJgBDg-j6K7fNg";
    private static final String FCM_URL = "https://fcm.googleapis.com/fcm/send";

    public static void addNotification(String title, String message, String imageUrl) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Notifications");

        int id = UUID.randomUUID().toString().hashCode();
        NotificationModel notification = new NotificationModel(id, title, message, System.currentTimeMillis(), imageUrl);
        databaseReference.child(String.valueOf(id)).setValue(notification)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firebase", "Thông báo đã được lưu vào Database");
                    sendFCMNotification(title, message, imageUrl); // Gửi kèm imageUrl
                })
                .addOnFailureListener(e -> Log.e("Firebase", "Lỗi khi lưu thông báo", e));
    }

    private static void sendFCMNotification(String title, String message, String imageUrl) {
        OkHttpClient client = new OkHttpClient();
        try {
            JSONObject json = new JSONObject();
            json.put("to", "/topics/all");
            JSONObject notification = new JSONObject();
            notification.put("title", title);
            notification.put("body", message);
            if (imageUrl != null && !imageUrl.isEmpty()) {
                notification.put("image", imageUrl); // Thêm ảnh vào notification
            }
            json.put("notification", notification);

            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json.toString());
            Request request = new Request.Builder()
                    .url(FCM_URL)
                    .addHeader("Authorization", "key=" + SERVER_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(okhttp3.Call call, IOException e) {
                    Log.e("FCM", "Lỗi gửi FCM: ", e);
                }

                @Override
                public void onResponse(okhttp3.Call call, Response response) throws IOException {
                    try {
                        if (response.isSuccessful()) {
                            Log.d("FCM", "Gửi FCM thành công: " + response.code());
                        } else {
                            Log.e("FCM", "Gửi FCM thất bại: " + response.code() + ", body: " + response.body().string());
                        }
                    } finally {
                        response.close();
                    }
                }
            });
        } catch (Exception e) {
            Log.e("FCM", "Lỗi tạo JSON hoặc gửi request: ", e);
        }
    }
}

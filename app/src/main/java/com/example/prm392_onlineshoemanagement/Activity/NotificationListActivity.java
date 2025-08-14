package com.example.prm392_onlineshoemanagement.Activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.NotificationAdapter;
import com.example.prm392_onlineshoemanagement.Model.NotificationModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class NotificationListActivity extends AppCompatActivity {

    private static final String TAG = "NotificationActivity";
    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<NotificationModel> notificationList;
    private DatabaseReference databaseReference;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_list);

        initViewAndData();

        // Ẩn ActionBar để tránh hiển thị tiêu đề mặc định
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Xử lý sự kiện
        listionOnClick();

        // Lấy danh sách thông báo từ Firebase Realtime Database
        getNotificationsFromDatabase();
    }

    private void getNotificationsFromDatabase() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "Nhận dữ liệu từ Firebase: " + snapshot.getValue());

                // Xóa dữ liệu cũ trước khi thêm mới
                notificationList.clear();

                if (!snapshot.exists()) {
                    Log.e(TAG, "Không có dữ liệu trong đường dẫn Firebase!");
                    Toast.makeText(NotificationListActivity.this, "Không có thông báo nào!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Duyệt qua dữ liệu
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    try {
                        Log.d(TAG, "Dữ liệu chi tiết: " + dataSnapshot.getValue());
                        NotificationModel notification = dataSnapshot.getValue(NotificationModel.class);

                        if (notification != null) {
                            Log.d(TAG, "Đã parse thành công: " + notification.toString());
                            notificationList.add(notification);
                        } else {
                            Log.e(TAG, "Parse thất bại cho: " + dataSnapshot.getKey());
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Lỗi khi parse dữ liệu: " + e.getMessage());
                    }
                }

                Log.d(TAG, "Tổng số thông báo: " + notificationList.size());
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Kiểm tra kết nối thất bại: " + error.getMessage());
            }
        });
    }

    private void listionOnClick() {
        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    private void initViewAndData() {
        btnBack = findViewById(R.id.backBtn);
        recyclerView = findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList);
        recyclerView.setAdapter(adapter);

        // Khởi tạo Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference("Notifications");
    }


}
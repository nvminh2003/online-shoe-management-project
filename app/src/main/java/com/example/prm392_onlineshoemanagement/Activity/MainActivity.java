package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;


import com.example.prm392_onlineshoemanagement.Fragment.CartFragment;
import com.example.prm392_onlineshoemanagement.Fragment.HomeFragment;
import com.example.prm392_onlineshoemanagement.Fragment.UserProfileFragment;
import com.example.prm392_onlineshoemanagement.Fragment.WishListFragment;
import com.example.prm392_onlineshoemanagement.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "FCM";
    private static final String ADMIN_UID = "UeXtAyAdiOea9s3yZ7b1SGNWfa62"; // UID admin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseMessaging.getInstance().subscribeToTopic("all")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Đăng ký nhận thông báo thành công!");
                    }
                });

        // Kiểm tra người dùng đã đăng nhập chưa
        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Kiểm tra nếu là Admin -> Chuyển sang AdminActivity
        if (ADMIN_UID.equals(currentUser.getUid())) {
            startActivity(new Intent(MainActivity.this, AdminActivity.class));
            finish();
            return;
        }


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    Log.d(TAG, "FCM Token: " + token);
                });

        // Ẩn ActionBar để tránh hiển thị tiêu đề mặc định
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        // Mặc định hiển thị HomeFragment khi mở ứng dụng
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                   .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }

        // Xử lý khi nhấn vào menu item
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override

            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;

                if (item.getItemId() == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                } else if (item.getItemId() == R.id.nav_cart) {
                    selectedFragment = new CartFragment();
                } else if (item.getItemId() == R.id.nav_profile) {
                    selectedFragment = new UserProfileFragment();
                } else if (item.getItemId() == R.id.nav_wishlist) {
                    selectedFragment = new WishListFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                }

                return true;
            }

        });
    }
}
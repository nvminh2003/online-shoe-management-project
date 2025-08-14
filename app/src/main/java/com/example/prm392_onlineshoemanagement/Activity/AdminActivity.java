package com.example.prm392_onlineshoemanagement.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;

import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.prm392_onlineshoemanagement.Fragment.AdminProfileFragment;
import com.example.prm392_onlineshoemanagement.Fragment.CategoryFragment;
import com.example.prm392_onlineshoemanagement.Fragment.ChatFragment;
import com.example.prm392_onlineshoemanagement.Fragment.OrdersFragment;
import com.example.prm392_onlineshoemanagement.Fragment.ProductDetailFragment;
import com.example.prm392_onlineshoemanagement.Fragment.ProductFragment;
import com.example.prm392_onlineshoemanagement.Fragment.ProductReviewFragment;
import com.example.prm392_onlineshoemanagement.Fragment.UserManageFragment;

import com.example.prm392_onlineshoemanagement.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {
    private Button logOutBtn;
    private FirebaseAuth auth;
    private SharedPreferences sharedPreferences;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        initViewUI();

        // Ẩn ActionBar để tránh hiển thị tiêu đề mặc định
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        // Mặc định hiển thị HomeFragment khi mở ứng dụng
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container1, new ProductFragment())
                    .commit();
        }

        listenOnClick();
    }

    private void initViewUI() {
        auth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        bottomNavigationView = findViewById(R.id.bottom_navigation_admin);


    }

    private void listenOnClick() {
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem item) {
                Fragment selectedFragment = null;

                if (item.getItemId() == R.id.nav_product) {
                    selectedFragment = new ProductFragment();
                } else if (item.getItemId() == R.id.nav_chat) {
                    selectedFragment = new ChatFragment();
                } else if (item.getItemId() == R.id.nav_profile_admin) {
                    selectedFragment = new AdminProfileFragment();
                } else if (item.getItemId() == R.id.nav_order) {
                    selectedFragment = new OrdersFragment();
                } else if (item.getItemId() == R.id.nav_more) {
                    android.widget.Toast.makeText(AdminActivity.this, "Clicked More", android.widget.Toast.LENGTH_SHORT).show();
                    android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(AdminActivity.this, bottomNavigationView, android.view.Gravity.END);
                    popupMenu.getMenu().add(0, 1001, 0, "Danh mục");
                    popupMenu.getMenu().add(0, 1002, 1, "Đánh giá");
                    popupMenu.setOnMenuItemClickListener(menuItem -> {
                        Fragment fragment = null;
                        if (menuItem.getItemId() == 1001) {
                            fragment = new com.example.prm392_onlineshoemanagement.Fragment.CategoryFragment(); // hoặc CategoryFragment nếu có
                        } else if (menuItem.getItemId() == 1002) {
                            fragment = new com.example.prm392_onlineshoemanagement.Fragment.ProductReviewFragment();
                        }
                        if (fragment != null) {
                            getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragment_container1, fragment)
                                    .commit();
                        }
                        return true;
                    });
                    popupMenu.show();
                    return false; // Không chuyển fragment khi click "More"
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container1, selectedFragment)
                            .commit();
                }

                return true;
            }
        });


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_admin);
        // Ẩn ActionBar để tránh hiển thị tiêu đề mặc định
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override

            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;

                if (item.getItemId() == R.id.nav_product) {
                    selectedFragment = new ProductFragment();
                } else if (item.getItemId() == R.id.nav_chat) {
                    selectedFragment = new ChatFragment();
                } else if (item.getItemId() == R.id.nav_profile_admin) {
                    selectedFragment = new AdminProfileFragment();
                } else if (item.getItemId() == R.id.nav_order) {
                    selectedFragment = new OrdersFragment();
                }else if (item.getItemId() == R.id.nav_more) {
                    Toast.makeText(AdminActivity.this, "Clicked More", Toast.LENGTH_SHORT).show();
                    PopupMenu popupMenu = new PopupMenu(AdminActivity.this, bottomNavigationView, Gravity.END);
                    popupMenu.getMenu().add(0, 1001, 0, "Danh mục");
                    popupMenu.getMenu().add(0, 1002, 1, "Đánh giá");
                    popupMenu.setOnMenuItemClickListener(menuItem -> {
                        Fragment fragment = null;
                        if (menuItem.getItemId() == 1001) {
                            fragment = new CategoryFragment(); // hoặc CategoryFragment nếu có
                        } else if (menuItem.getItemId() == 1002) {
                            fragment = new ProductReviewFragment();
                        }
                        if (fragment != null) {
                            getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragment_container1, fragment)
                                    .commit();
                        }
                        return true;
                    });
                    popupMenu.show();
                    return false; // Không chuyển fragment khi click "More"
                }
//                else if (item.getItemId() == R.id.nav_category) {
//                    selectedFragment = new CategoryFragment();
//                }


                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container1, selectedFragment)
                            .commit();
                }

                return true;
            }

        });
    }
}
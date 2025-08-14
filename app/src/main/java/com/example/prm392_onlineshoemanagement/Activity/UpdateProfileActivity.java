package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prm392_onlineshoemanagement.Model.User;
import com.example.prm392_onlineshoemanagement.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.app.DatePickerDialog;

import java.util.Calendar;

import android.widget.ArrayAdapter;

import com.bumptech.glide.Glide;

public class UpdateProfileActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPhone, edtDob;
    private Spinner spinnerGender;
    private Button btnUpdate, btnBack;
    private FirebaseUser currentUser;
    private DatabaseReference database;

    private EditText edtAvatarUrl;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize Firebase
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        database = FirebaseDatabase.getInstance().getReference();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        //Lay thon tin nguoi dung
        String uid = currentUser.getUid();
        loadUserInfo(uid);

        //Initialize views
        initViews();

        //Listion on click
        listionOnClick();
    }

    private void loadUserInfo(String uid) {
        DatabaseReference userRef = database.child("Users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        // Load avatar from URL using Glide
                        ImageView avatarImage = findViewById(R.id.avatarImage);
                        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                            Glide.with(UpdateProfileActivity.this)
                                    .load(user.getAvatar())
                                    .placeholder(R.drawable.ic_avartar)
                                    .error(R.drawable.ic_avartar)
                                    .circleCrop()
                                    .into(avatarImage);
                        } else {
                            avatarImage.setImageResource(R.drawable.ic_avartar);
                        }
                        edtName.setText(user.getName());
                        edtEmail.setText(user.getEmail());
                        edtPhone.setText(user.getPhone());
                        String gender = user.getGender();
                        if (gender != null) {
                            if (gender.equals("Nam")) {
                                spinnerGender.setSelection(0);
                            } else if (gender.equals("Nữ")) {
                                spinnerGender.setSelection(1);
                            } else {
                                spinnerGender.setSelection(2); // gender other
                            }
                        }
                        edtDob.setText(user.getDob());
                        if (user.getAvatar() != null) {
                            edtAvatarUrl.setText(user.getAvatar());
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UpdateProfileActivity.this, "Lỗi khi tải dữ liệu người dùng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void listionOnClick() {
        btnUpdate.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String dob = edtDob.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();
            String avatarUrl = edtAvatarUrl.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || dob.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            } else {
                if (phone.length() != 10) {
                    Toast.makeText(this, "Số điện thoại phải có 10 chữ số", Toast.LENGTH_SHORT).show();
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!avatarUrl.isEmpty()) {
                    if (!Patterns.WEB_URL.matcher(avatarUrl).matches()) {
                        Toast.makeText(this, "Đường link ảnh không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else {
                    avatarUrl = "";
                }

                User user = new User(name, email, phone, gender, dob, avatarUrl);
                String uid = currentUser.getUid();
                updateUserInfo(uid, user);
            }
        });

        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void updateUserInfo(String uid, User user) {
        database.child("Users").child(uid).setValue(user)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Reload user info after update
                            loadUserInfo(uid);
                            Toast.makeText(UpdateProfileActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(UpdateProfileActivity.this, "Lỗi khi cập nhật", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void initViews() {
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtDob = findViewById(R.id.edtDob);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnUpdate = findViewById(R.id.btnUpdate);
        edtAvatarUrl = findViewById(R.id.edtAvatarUrl);
        btnBack = findViewById(R.id.backBtn);

        // Thêm vào sau khi spinnerGender = findViewById(R.id.spinnerGender);
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Nam", "Nữ", "Khác"}
        );
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
        edtDob.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    UpdateProfileActivity.this,
                    (view, year1, month1, dayOfMonth) -> {
                        // Định dạng ngày/tháng/năm
                        String date = String.format("%02d/%02d/%04d", dayOfMonth, month1 + 1, year1);
                        edtDob.setText(date);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }
}
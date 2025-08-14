package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {
    private EditText username, password;
    private Button loginButton;
    private TextView registerRedirectText, forgotPassword;
    ImageView passwordToggle;
    private FirebaseAuth auth;
    private SharedPreferences sharedPreferences;
    private static final String ADMIN_UID = "UeXtAyAdiOea9s3yZ7b1SGNWfa62"; // UID mới của admin

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        checkStatusLogin();

        initViewUI();

        listenOnClick();

    }
    private void initViewUI() {
        username = findViewById(R.id.username_input);
        password = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_btn);
        forgotPassword = findViewById(R.id.resetPassword);
        registerRedirectText = findViewById(R.id.registerRedirectText);
        passwordToggle = findViewById(R.id.password_toggle);
        auth = FirebaseAuth.getInstance();
        Intent intent = getIntent();
        String email = intent.getStringExtra("email");
        if (email != null) {
            username.setText(email);
        }
    }

    private void checkStatusLogin() {
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedUsedId =sharedPreferences.getString("User_UID", "");

        if (!savedUsedId.isEmpty()){
            if (savedUsedId.equals(ADMIN_UID)){
//                startActivity(new Intent(LoginActivity.this, AdminActivity.class));
            }else {
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
            }
            finish();
        }else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_LONG).show();
        }
    }

    private void listenOnClick() {
        loginButton.setOnClickListener(v -> {
            String email = username.getText().toString();
            String pass = password.getText().toString();

            if(!email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()){
                if(!pass.isEmpty()){
                auth.signInWithEmailAndPassword(email, pass)
                        .addOnSuccessListener(authResult -> {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                String uid = user.getUid();
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putString("User_UID", uid);
                                editor.apply();
                                if (ADMIN_UID.equals(uid)) {
                                    Toast.makeText(LoginActivity.this, "Chào mừng Admin!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(LoginActivity.this, "Chào mứng đến với cửa hàng!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                    startActivity(intent);
                                }
                                finish();
                            }else {
                                Toast.makeText(LoginActivity.this, "Error: FirebaseUser is null", Toast.LENGTH_LONG).show();
                            }

                        })
                        .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Đăng nhập thất bại!", Toast.LENGTH_LONG).show());
                }else {
                    password.setError("Empty fields are not allowed");
                }
            }else {
                username.setError("Vui lòng nhập đúng email");
            }
        });
        forgotPassword.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot, null);
            EditText emailBox = dialogView.findViewById(R.id.emailBox);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();

            dialogView.findViewById(R.id.btnReset).setOnClickListener(vDialog -> {
                String email = emailBox.getText().toString();
                if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(LoginActivity.this, "Nhập email để đăng ký", Toast.LENGTH_SHORT).show();
                    return;
                }
                auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Kiểm tra email", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(LoginActivity.this, "Không thể gửi email đặt lại", Toast.LENGTH_SHORT).show();
                    }
                });
            });

            dialogView.findViewById(R.id.btnCancel).setOnClickListener(vDialog -> dialog.dismiss());

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            }
            dialog.show();
        });
        registerRedirectText.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        passwordToggle.setOnClickListener(v -> {
            if (isPasswordVisible) {
                // Ẩn mật khẩu
                password.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                passwordToggle.setImageResource(R.drawable.ic_visibility_off);
                isPasswordVisible = false;
            } else {
                // Hiện mật khẩu
                password.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                passwordToggle.setImageResource(R.drawable.ic_visibility);
                isPasswordVisible = true;
            }

            // Di chuyển con trỏ về cuối text
            password.setSelection(password.getText().length());
        });
    }
}
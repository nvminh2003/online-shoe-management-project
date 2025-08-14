package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class RegisterActivity extends AppCompatActivity {

    private EditText username, password, confirmPassword;
    private Button registerButton;
    private TextView loginRedirectText;
    private ImageView passwordToggler, confirmPasswordToggler;
    private FirebaseAuth auth;
    private DatabaseReference mDatabase; // Khai báo mDatabase

    final boolean[] isPasswordVisible = {false};
    final boolean[] isConfirmVisible = {false};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        initViewUI();

        listenOnClick();
    }

    private void initViewUI() {
        username = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmPassword);
        registerButton = findViewById(R.id.registerButton);
        loginRedirectText = findViewById(R.id.loginRedirectText);
        passwordToggler = findViewById(R.id.password_toggle_register);
        confirmPasswordToggler = findViewById(R.id.confirm_password_toggle_register);
        auth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("Users"); // Khởi tạo mDatabase
    }

    private void listenOnClick() {
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String usernameText = String.valueOf(username.getText());
                String passwordText = String.valueOf(password.getText());
                String passwordConfirmText = String.valueOf(confirmPassword.getText());

                if (TextUtils.isEmpty(usernameText) || TextUtils.isEmpty(passwordText)) {
                    Toast.makeText(RegisterActivity.this, "Nhập email và mật khẩu", Toast.LENGTH_SHORT).show();
                } else {
                    if (!passwordText.equals(passwordConfirmText)) {
                        Toast.makeText(RegisterActivity.this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    auth.createUserWithEmailAndPassword(usernameText, passwordText).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                FirebaseUser user = auth.getCurrentUser();
                                saveUserProfile(user); // Gọi hàm lưu thông tin người dùng
                                Toast.makeText(RegisterActivity.this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                intent.putExtra("email", usernameText);
                                startActivity(intent);
                            } else {
                                Toast.makeText(RegisterActivity.this, "Đăng ký không thành công: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
        });

        loginRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            }
        });

        passwordToggler.setOnClickListener(v -> {
            if (isPasswordVisible[0]) {
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                passwordToggler.setImageResource(R.drawable.ic_visibility_off);
            } else {
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                passwordToggler.setImageResource(R.drawable.ic_visibility);
            }
            isPasswordVisible[0] = !isPasswordVisible[0];
            password.setSelection(password.getText().length());
        });

        confirmPasswordToggler.setOnClickListener(v -> {
            if (isConfirmVisible[0]) {
                confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                confirmPasswordToggler.setImageResource(R.drawable.ic_visibility_off);
            } else {
                confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                confirmPasswordToggler.setImageResource(R.drawable.ic_visibility);
            }
            isConfirmVisible[0] = !isConfirmVisible[0];
            confirmPassword.setSelection(confirmPassword.getText().length());
        });
    }

    public void saveUserProfile(FirebaseUser firebaseUser) {
        String userId = firebaseUser.getUid();

        String name = "";
        String email = firebaseUser.getEmail();
        String phone = "";
        String gender = "";
        String dob = "";
        String avatar = "";

        User userProfile = new User(name, email, phone, gender, dob, avatar);

        mDatabase.child(userId).setValue(userProfile)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, "User profile saved successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Lỗi khi lưu hồ sơ người dùng", Toast.LENGTH_SHORT).show();
                    }
                });
    }


}
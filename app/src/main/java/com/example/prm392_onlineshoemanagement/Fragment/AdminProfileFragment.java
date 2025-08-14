package com.example.prm392_onlineshoemanagement.Fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.prm392_onlineshoemanagement.Activity.LoginActivity;
import com.example.prm392_onlineshoemanagement.Activity.NotificationListActivity;
import com.example.prm392_onlineshoemanagement.Activity.UpdateProfileActivity;
import com.example.prm392_onlineshoemanagement.Model.User;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminProfileFragment extends Fragment {
    private TextView userNameTextView, userEmailTextView, tvUpdateProfile, tvNotification;

    private FirebaseAuth auth;
    private DatabaseReference database;
    Button logOutButton;
    Button RateButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_profile, container, false);

        // Khởi tạo các thành phần giao diện
        initViewUI(view);

        // Khởi tạo Firebase Authentication
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            loadUserData(uid);
        }

        // Xử lý sự kiện
        listionOnClick(view);
        return view;
    }

    private void initViewUI(View view) {
        userNameTextView = view.findViewById(R.id.userNameTextView1);
        userEmailTextView = view.findViewById(R.id.userEmailTextView1);
        logOutButton = view.findViewById(R.id.logOut_btn1);
        tvUpdateProfile = view.findViewById(R.id.tvUpdateProfile1);
        tvNotification = view.findViewById(R.id.tvNotification1);
    }

    private void listionOnClick(View view) {
        //Điều hướng đến trang notification
        tvNotification.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotificationListActivity.class);
            startActivity(intent);
        });

        // Điều hướng đến trang UpdateProfile
        TextView tvUpdateProfile = view.findViewById(R.id.tvUpdateProfile1);
        tvUpdateProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), UpdateProfileActivity.class);
            startActivityForResult(intent, 1);  // Use a requestCode to get the result back
        });

        // Logout, điều hướng đến trang Login
        logOutButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirmlogout, null);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();

            Button btnYes = dialogView.findViewById(R.id.btnYes);
            Button btnNo = dialogView.findViewById(R.id.btnNo);

            btnYes.setOnClickListener(view1 -> {
                auth.signOut();
                Toast.makeText(getActivity(), "Logout Successfully", Toast.LENGTH_SHORT).show();
                // Xóa trạng thái đăng nhập khỏi SharedPreferences
                SharedPreferences.Editor editor = requireActivity().getSharedPreferences("UserPrefs", requireActivity().MODE_PRIVATE).edit();
                editor.clear(); // Xóa hết dữ liệu SharedPreferences
                editor.apply();

                FirebaseAuth.getInstance().signOut(); // Đăng xuất FirebaseAuth

                Toast.makeText(getActivity(), "Logout Successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

                // Chuyển về màn hình Login
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

            });

            btnNo.setOnClickListener(view12 -> dialog.dismiss());

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            }
            dialog.show();
        });

    }

    private void loadUserData(String uid) {
        DatabaseReference userRef = database.child("users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    User user = dataSnapshot.getValue(User.class);
                    if (user != null) {
                        userEmailTextView.setText(user.getEmail());
                        userNameTextView.setText(user.getName());
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Lỗi khi tải dữ liệu người dùng", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

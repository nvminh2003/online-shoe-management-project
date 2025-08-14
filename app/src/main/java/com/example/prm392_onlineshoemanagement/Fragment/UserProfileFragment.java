package com.example.prm392_onlineshoemanagement.Fragment;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Activity.ChatActivity;
import com.example.prm392_onlineshoemanagement.Activity.LoginActivity;
import com.example.prm392_onlineshoemanagement.Activity.MyOrdersActivity;
import com.example.prm392_onlineshoemanagement.Activity.NotificationListActivity;
import com.example.prm392_onlineshoemanagement.Activity.UpdateProfileActivity;
import com.example.prm392_onlineshoemanagement.Model.User;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserProfileFragment extends Fragment {
    private TextView userNameTextView, userEmailTextView, tvChat, tvNotification, tvUpdateProfile, tvMyOrders;
    private Button logOutButton, RateButton;
    private FirebaseAuth auth;
    private DatabaseReference database;
    private ImageView imageView;

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.activity_user_profile, container, false);

        initViewAndDatabase(view);

        // Get current user information
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            loadUserInfo(uid); // Load user information
        }

        // Listen to click events
        listenOnClick();

        return view; // chỉ gọi return view một lần
    }

    private void initViewAndDatabase(View view) {
        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // Initialize views
        userNameTextView = view.findViewById(R.id.userNameTextView);
        userEmailTextView = view.findViewById(R.id.userEmailTextView);
        imageView = view.findViewById(R.id.avatarImage);

        // Navigate to Chat Activity
        tvChat = view.findViewById(R.id.tvChat);
        // Navigate to Notification Activity
        tvNotification = view.findViewById(R.id.tvNotification);
        // Navigate to Update Profile Activity
        tvUpdateProfile = view.findViewById(R.id.tvUpdateProfile);
        // Navigate to My Orders Activity
        tvMyOrders = view.findViewById(R.id.tvMyOrders);
        // Log out functionality
        logOutButton = view.findViewById(R.id.logOut_btn);
    }

    private void listenOnClick() {
        // Listen to click events
        tvChat.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChatActivity.class);
            startActivity(intent);
        });

        // Navigate to Notification Activity
        tvNotification.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotificationListActivity.class);
            startActivity(intent);
        });

        // Navigate to Update Profile Activity
        tvUpdateProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), UpdateProfileActivity.class);
            startActivityForResult(intent, 1);  // Use a requestCode to get the result back
        });

        // Navigate to My Orders Activity
        tvMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MyOrdersActivity.class);
            startActivity(intent);
        });

        // Log out functionality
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {
            // Get updated data from the result
            String updatedName = data.getStringExtra("updatedName");
            String updatedEmail = data.getStringExtra("updatedEmail");
            String updatedPhone = data.getStringExtra("updatedPhone");
            String updatedGender = data.getStringExtra("updatedGender");
            String updatedDob = data.getStringExtra("updatedDob");
            String updateAvartar = data.getStringExtra("updateAvartar");

            // Update UI with the new data
            userNameTextView.setText(updatedName);
            userEmailTextView.setText(updatedEmail);
            if (updateAvartar != null && !updateAvartar.isEmpty()) {
                Glide.with(requireContext())
                        .load(updateAvartar)
                        .placeholder(R.drawable.ic_avartar)
                        .error(R.drawable.ic_avartar)
                        .circleCrop()
                        .into(imageView);
            }

            // Optionally, save the data to Firebase if needed
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                String uid = currentUser.getUid();
                User updatedUser = new User(updatedName, updatedEmail, updatedPhone, updatedGender, updatedDob, updateAvartar);
                database.child("Users").child(uid).setValue(updatedUser);
            }
        }
    }

    // Method to load user info from Firebase Realtime Database
    private void loadUserInfo(String uid) {
        DatabaseReference userRef = database.child("Users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    User user = dataSnapshot.getValue(User.class);
                    if (user != null) {
                        userEmailTextView.setText(user.getEmail());
                        userNameTextView.setText(user.getName());
                        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                            Glide.with(requireContext())
                                    .load(user.getAvatar())
                                    .placeholder(R.drawable.ic_avartar)
                                    .error(R.drawable.ic_avartar)
                                    .circleCrop()
                                    .into(imageView);
                        } else {
                            imageView.setImageResource(R.drawable.ic_avartar);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getActivity(), "Lỗi khi tải dữ liệu người dùng", Toast.LENGTH_SHORT).show();
            }
        });
    }

}

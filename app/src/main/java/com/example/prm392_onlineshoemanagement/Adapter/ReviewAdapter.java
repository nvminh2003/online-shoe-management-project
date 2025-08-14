package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.Review;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {
    private ArrayList<Review> reviewList;

    public ReviewAdapter(ArrayList<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        
        // Lấy tên người dùng từ Firebase bằng userId và hiển thị lên TextView
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users")
                .child(review.getUserId());
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String userName = snapshot.child("name").getValue(String.class);
                    if (userName != null && !userName.isEmpty()) {
                        holder.userNameTextView.setText(userName);
                    } else {
                        holder.userNameTextView.setText("Người dùng");
                    }
                } else {
                    holder.userNameTextView.setText("Người dùng");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                holder.userNameTextView.setText("Người dùng");
            }
        });

        // Set rating
        holder.ratingBar.setRating(review.getRating());

        // Set comment nếu có
        if (review.getComment() != null && !review.getComment().isEmpty()) {
            holder.commentTextView.setText(review.getComment());
            holder.commentTextView.setVisibility(View.VISIBLE);
        } else {
            holder.commentTextView.setVisibility(View.GONE);
        }

        // Format và set thời gian
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String formattedDate = sdf.format(new Date(review.getTimestamp()));
        holder.timestampTextView.setText(formattedDate);
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;
        RatingBar ratingBar;
        TextView commentTextView;
        TextView timestampTextView;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.review_user_name);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            commentTextView = itemView.findViewById(R.id.comment_input);
            timestampTextView = itemView.findViewById(R.id.review_timestamp);
        }
    }
}

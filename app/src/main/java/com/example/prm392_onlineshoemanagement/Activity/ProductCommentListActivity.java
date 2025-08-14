package com.example.prm392_onlineshoemanagement.Activity;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prm392_onlineshoemanagement.Model.Review;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ProductCommentListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReviewAdapter adapter;
    private List<Review> reviewList;
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_comment_list);

        initData();
        initView();
        initRecyclerView();
        initEvents();
        loadReviews();
    }

    // Khởi tạo danh sách và nhận productId từ intent
    private void initData() {
        reviewList = new ArrayList<>();
        productId = getIntent().getStringExtra("productId");
    }

    // Gán các view từ layout
    private void initView() {
        recyclerView = findViewById(R.id.recyclerViewReview);
    }

    // Thiết lập RecyclerView
    private void initRecyclerView() {
        adapter = new ReviewAdapter(reviewList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    // Xử lý sự kiện nút Back
    private void initEvents() {
        findViewById(R.id.backBtnComment).setOnClickListener(v -> finish());
    }

    // Tải dữ liệu đánh giá từ Firebase
    private void loadReviews() {
        DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");
        reviewRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Review review = data.getValue(Review.class);
                    if (review != null && String.valueOf(review.getProductId()).equals(productId)) {
                        reviewList.add(review);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductCommentListActivity.this, "Lỗi tải review", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -------------------- Adapter --------------------

    public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {
        private final List<Review> reviews;

        public ReviewAdapter(List<Review> reviews) {
            this.reviews = reviews;
        }

        @NonNull
        @Override
        public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_review_rating, parent, false);
            return new ReviewViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
            Review review = reviews.get(position);
            holder.bind(review);
        }

        @Override
        public int getItemCount() {
            return reviews.size();
        }

        class ReviewViewHolder extends RecyclerView.ViewHolder {
            private final android.widget.TextView tvComment;
            private final android.widget.TextView tvTime;
            private final android.widget.RatingBar ratingBar;

            public ReviewViewHolder(@NonNull View itemView) {
                super(itemView);
                tvComment = itemView.findViewById(R.id.tvComment);
                tvTime = itemView.findViewById(R.id.tvTime);
                ratingBar = itemView.findViewById(R.id.ratingBarReview);
            }

            public void bind(Review review) {
                tvComment.setText(review.getComment());
                ratingBar.setRating(review.getRating());
                tvTime.setText(formatTime(review.getTimestamp()));
            }
        }

        private String formatTime(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
    }
}

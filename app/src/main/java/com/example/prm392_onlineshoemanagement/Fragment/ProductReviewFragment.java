package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.Review;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductReviewFragment extends Fragment {
    private RecyclerView recyclerView;
    private ProductReviewAdapter adapter;
    private List<ProductModel> productList = new ArrayList<>();
    private Map<String, Float> avgRatingMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_review, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewProductReview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductReviewAdapter(productList, avgRatingMap);
        recyclerView.setAdapter(adapter);
        loadProductsAndReviews();
        return view;
    }

    private void loadProductsAndReviews() {
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product");
        DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");

        // Lấy tất cả review trước
        reviewRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot reviewSnapshot) {
                Map<String, List<Float>> productRatings = new HashMap<>();
                for (DataSnapshot reviewData : reviewSnapshot.getChildren()) {
                    // Lấy từng trường đúng kiểu dữ liệu
                    String productId = String.valueOf(reviewData.child("productId").getValue());
                    Float rating = null;
                    try {
                        rating = Float.parseFloat(String.valueOf(reviewData.child("rating").getValue()));
                    } catch (Exception e) {
                        rating = 0f;
                    }
                    if (productId != null && rating != null) {
                        if (!productRatings.containsKey(productId)) {
                            productRatings.put(productId, new ArrayList<>());
                        }
                        productRatings.get(productId).add(rating);
                    }
                }
                // Tính rating trung bình cho từng sản phẩm
                avgRatingMap.clear();
                for (Map.Entry<String, List<Float>> entry : productRatings.entrySet()) {
                    List<Float> ratings = entry.getValue();
                    float avg = 0f;
                    if (ratings != null && !ratings.isEmpty()) {
                        float sum = 0f;
                        for (Float r : ratings) sum += r;
                        avg = sum / ratings.size();
                    }
                    avgRatingMap.put(entry.getKey(), avg);
                }
                // Lấy danh sách sản phẩm
                productRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot productSnapshot) {
                        productList.clear();
                        for (DataSnapshot productData : productSnapshot.getChildren()) {
                            ProductModel product = productData.getValue(ProductModel.class);
                            if (product != null) {
                                productList.add(product);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // Adapter cho RecyclerView
    public class ProductReviewAdapter extends RecyclerView.Adapter<ProductReviewAdapter.ProductViewHolder> {
        private List<ProductModel> products;
        private Map<String, Float> avgRatingMap;
        public ProductReviewAdapter(List<ProductModel> products, Map<String, Float> avgRatingMap) {
            this.products = products;
            this.avgRatingMap = avgRatingMap;
        }
        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_review, parent, false);
            return new ProductViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            ProductModel product = products.get(position);
            holder.tvProductName.setText(product.getTitle());
            float avgRating = avgRatingMap.containsKey(String.valueOf(product.getId())) ? avgRatingMap.get(String.valueOf(product.getId())) : 0f;
            holder.ratingBar.setRating(avgRating);
            String firstPicUrl = null;
            if (product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
                firstPicUrl = product.getPicUrl().get(0);
            }
            Glide.with(holder.itemView.getContext())
                    .load(firstPicUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(holder.imgProduct);
            // Sự kiện click mở ProductCommentListActivity
            holder.itemView.setOnClickListener(v -> {
                String productIdStr = String.valueOf(product.getId());
                DatabaseReference reviewRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Reviews");
                reviewRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                        boolean hasReview = false;
                        for (com.google.firebase.database.DataSnapshot data : snapshot.getChildren()) {
                            String reviewProductId = String.valueOf(data.child("productId").getValue());
                            if (productIdStr.equals(reviewProductId)) {
                                hasReview = true;
                                break;
                            }
                        }
                        if (hasReview) {
                            android.content.Intent intent = new android.content.Intent(holder.itemView.getContext(), com.example.prm392_onlineshoemanagement.Activity.ProductCommentListActivity.class);
                            intent.putExtra("productId", productIdStr);
                            holder.itemView.getContext().startActivity(intent);
                        } else {
                            android.widget.Toast.makeText(holder.itemView.getContext(), "Sản phẩm này chưa có bình luận nào!", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        android.widget.Toast.makeText(holder.itemView.getContext(), "Lỗi kiểm tra bình luận!", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
        @Override
        public int getItemCount() {
            return products.size();
        }
        class ProductViewHolder extends RecyclerView.ViewHolder {
            ImageView imgProduct;
            TextView tvProductName;
            RatingBar ratingBar;
            public ProductViewHolder(@NonNull View itemView) {
                super(itemView);
                imgProduct = itemView.findViewById(R.id.imgProduct);
                tvProductName = itemView.findViewById(R.id.tvProductName);
                ratingBar = itemView.findViewById(R.id.ratingBar);
            }
        }
    }
} 
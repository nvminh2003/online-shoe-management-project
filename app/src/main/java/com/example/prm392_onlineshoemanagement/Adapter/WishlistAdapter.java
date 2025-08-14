package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Fragment.ProductDetailFragment;
import com.example.prm392_onlineshoemanagement.R;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DecimalFormat;
import java.util.List;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder>{
    private List<ProductModel> productList;
    private FragmentActivity activity;

    // Constructor nhận danh sách sản phẩm yêu thích
    public WishlistAdapter(List<ProductModel> productList, FragmentActivity activity) {
        this.productList = productList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.viewholder_wishlist, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductModel item = productList.get(position);

        holder.titleTextView.setText(item.getTitle());
        // Format giá tiền
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(item.getPrice()) + " đ";
        holder.priceTextView.setText(formattedPrice);
        holder.ratingTextView.setText(String.format("%.1f", item.getRating()));
        // Sử dụng Glide để tải ảnh sản phẩm vào ImageView
        if (item.getPicUrl() != null && !item.getPicUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getPicUrl().get(0))
                    .placeholder(R.drawable.ic_avartar)
                    .into(holder.productImageView);
        } else {
            holder.productImageView.setImageResource(R.drawable.ic_avartar);
        }

        holder.ratingImageView.setImageResource(R.drawable.star);

        // Chuyển hướng đến ProductDetailFragment với ID sản phẩm
        holder.itemView.setOnClickListener(v -> {
            ProductDetailFragment fragment = ProductDetailFragment.newInstance(item.getId());
            activity.getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack("WishlistFragment")
                    .commit();
        });

        // Xử lý sự kiện nhấn vào nút yêu thích (favBtn) để xóa sản phẩm khỏi wishlist
        holder.favBtn.setOnClickListener(v -> {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            if (auth.getCurrentUser() != null) {
                String userId = auth.getCurrentUser().getUid();
                DatabaseReference wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist").child(userId);
                wishlistRef.child(String.valueOf(item.getId())).removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION && pos < productList.size()) {
                            productList.remove(pos);
                            notifyItemRemoved(pos);
                            android.widget.Toast.makeText(holder.itemView.getContext(), "Sản phẩm đã bị bỏ ra khỏi wishlist", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImageView, ratingImageView;
        TextView titleTextView, priceTextView, ratingTextView;
        ImageButton favBtn; // Nút yêu thích để xóa sản phẩm khỏi wishlist

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ các view
            productImageView = itemView.findViewById(R.id.pict);
            ratingImageView = itemView.findViewById(R.id.start);
            titleTextView = itemView.findViewById(R.id.titleTxt);
            priceTextView = itemView.findViewById(R.id.priceTxt);
            ratingTextView = itemView.findViewById(R.id.ratetxt);
            favBtn = itemView.findViewById(R.id.favBtn); // Nút yêu thích để xóa sản phẩm
        }
    }

}

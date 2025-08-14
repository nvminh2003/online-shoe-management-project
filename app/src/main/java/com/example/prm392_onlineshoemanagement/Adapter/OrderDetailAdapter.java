package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.content.res.ColorStateList;
import androidx.core.content.ContextCompat;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.R;
import com.example.prm392_onlineshoemanagement.Model.Review;
import java.util.HashMap;

import java.text.DecimalFormat;
import java.util.List;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.OrderDetailViewHolder> {

    private List<OrderDetailModel> orderDetailList;
    private List<String> productNames;
    private List<String> sizeNames;
    private List<String> colorNames;
    private List<String> productImages; // Danh sách url ảnh sản phẩm
    private OnRatingClickListener ratingClickListener;
    private HashMap<String, Review> reviewMap = new HashMap<>();
    public void setReviewMap(HashMap<String, Review> reviewMap) {
        this.reviewMap = reviewMap;
    }
    public interface OnRatingClickListener {
        void onRatingClick(OrderDetailModel orderDetail, int position);
    }
    public void setOnRatingClickListener(OnRatingClickListener listener) {
        this.ratingClickListener = listener;
    }

    // Constructor nhận thêm productImages
    private List<String> orderDetailRowIds; // Thêm trường này vào class

    public OrderDetailAdapter(List<OrderDetailModel> orderDetailList, List<String> productNames, List<String> sizeNames, List<String> colorNames, List<String> productImages, List<String> orderDetailRowIds) {
        this.orderDetailList = orderDetailList;
        this.productNames = productNames;
        this.sizeNames = sizeNames;
        this.colorNames = colorNames;
        this.productImages = productImages;
        this.orderDetailRowIds = orderDetailRowIds;
    }

    // Hàm tạo ViewHolder cho từng item
    @Override
    public OrderDetailViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_detail, parent, false);
        return new OrderDetailViewHolder(view);
    }

    // Hàm bind dữ liệu vào từng item của RecyclerView
    @Override
    public void onBindViewHolder(OrderDetailViewHolder holder, int position) {
        OrderDetailModel orderDetail = orderDetailList.get(position);

        // Hiển thị tên sản phẩm
        holder.productNameTextView.setText(productNames.size() > position ? productNames.get(position) : "");
        // Hiển thị size
        holder.sizeTextView.setText(sizeNames.size() > position ? ("Kích cỡ: " + sizeNames.get(position)) : "");
        // Hiển thị tên màu (text)
        holder.colorTextView.setText(colorNames.size() > position ? ("Màu: " + colorNames.get(position)) : "");
        // Hiển thị giá và số lượng
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(orderDetail.getPrice()) + " ₫";
        holder.priceTextView.setText(formattedPrice);
        holder.quantityTextView.setText(String.valueOf(orderDetail.getQuantity()));
        // Hiển thị ảnh sản phẩm bằng Glide
        if (productImages.size() > position && productImages.get(position) != null && !productImages.get(position).isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(productImages.get(position))
                    .into(holder.productImageView);
        } else {
            holder.productImageView.setImageResource(R.drawable.ic_avartar); // Ảnh mặc định nếu không có
        }
        // Đổi text và màu nút đánh giá nếu đã có review
        String orderDetailRowId = (orderDetailRowIds != null && orderDetailRowIds.size() > position) ? orderDetailRowIds.get(position) : null;
        if (orderDetailRowId != null && reviewMap != null && reviewMap.containsKey(orderDetailRowId)) {
            holder.ratingBtn.setText("Xem đánh giá");
            holder.ratingBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark)));
        } else {
            holder.ratingBtn.setText("Đánh giá");
            holder.ratingBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_light)));
        }
        // Xử lý nút đánh giá
        holder.ratingBtn.setOnClickListener(v -> {
            if (ratingClickListener != null) {
                ratingClickListener.onRatingClick(orderDetail, position);
            }
        });
    }

    // Trả về số lượng item
    @Override
    public int getItemCount() {
        return orderDetailList.size();
    }

    // ViewHolder ánh xạ các view trong layout item_order_detail
    public static class OrderDetailViewHolder extends RecyclerView.ViewHolder {
        TextView productNameTextView, sizeTextView, priceTextView, quantityTextView;
        ImageView productImageView;
        TextView colorTextView; // Chỉ giữ lại TextView cho tên màu
        Button ratingBtn;
        public OrderDetailViewHolder(View itemView) {
            super(itemView);
            productNameTextView = itemView.findViewById(R.id.item_cart_name);
            sizeTextView = itemView.findViewById(R.id.itemSize);
            priceTextView = itemView.findViewById(R.id.item_cart_price);
            quantityTextView = itemView.findViewById(R.id.item_cart_quantity);
            productImageView = itemView.findViewById(R.id.itemImage);
            colorTextView = itemView.findViewById(R.id.itemColor); // ánh xạ TextView màu
            ratingBtn = itemView.findViewById(R.id.ratingBtn);
        }
    }
}
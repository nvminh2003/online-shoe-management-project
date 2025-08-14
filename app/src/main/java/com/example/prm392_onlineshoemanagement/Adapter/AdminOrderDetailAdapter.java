package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.R;

import java.util.List;

public class AdminOrderDetailAdapter extends RecyclerView.Adapter<AdminOrderDetailAdapter.ViewHolder> {
    private List<OrderDetailModel> orderDetailList;
    private List<String> productNames;
    private List<String> sizeNames;
    private List<String> colorNames;
    private List<String> productImages;

    public AdminOrderDetailAdapter(List<OrderDetailModel> orderDetailList, List<String> productNames, List<String> sizeNames, List<String> colorNames, List<String> productImages) {
        this.orderDetailList = orderDetailList;
        this.productNames = productNames;
        this.sizeNames = sizeNames;
        this.colorNames = colorNames;
        this.productImages = productImages;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_item_san_pham, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderDetailModel orderDetail = orderDetailList.get(position);
        // Set product name, size, color, image if available
        if (productNames != null && productNames.size() > position) {
            holder.txtProductName.setText(productNames.get(position));
        } else {
            holder.txtProductName.setText("");
        }
        if (sizeNames != null && sizeNames.size() > position) {
            holder.txtSize.setText("Kích cỡ: " + sizeNames.get(position));
        } else {
            holder.txtSize.setText("");
        }
        if (colorNames != null && colorNames.size() > position) {
            holder.txtColor.setText("Màu: " + colorNames.get(position));
        } else {
            holder.txtColor.setText("");
        }
        holder.txtQuantity.setText("SL: " + orderDetail.getQuantity());
        // Định dạng giá tiền: có dấu chấm, không có số lẻ, và kết thúc bằng 'đ'
        String formattedPrice = String.format("%,.0f đ", orderDetail.getPrice());
        holder.txtPrice.setText(formattedPrice);
        // Load ảnh sản phẩm bằng Glide
        if (productImages != null && productImages.size() > position) {
            Glide.with(holder.itemView.getContext())
                    .load(productImages.get(position))
                    .placeholder(R.drawable.ic_avatar)
                    .error(R.drawable.ic_avatar)
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.ic_avatar);
        }
    }

    @Override
    public int getItemCount() {
        return orderDetailList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtProductName, txtQuantity, txtSize, txtColor, txtPrice;
        ImageView imgProduct;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtProductName = itemView.findViewById(R.id.txtTenSanPham);
            txtQuantity = itemView.findViewById(R.id.txtSoLuong);
            txtSize = itemView.findViewById(R.id.txtSize);
            txtColor = itemView.findViewById(R.id.txtColor); // Thêm TextView cho màu
            txtPrice = itemView.findViewById(R.id.txtGia);
            imgProduct = itemView.findViewById(R.id.imgProduct);
        }
    }
}

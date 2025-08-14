package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.R;

import java.util.ArrayList;

public class SizeAdapter extends RecyclerView.Adapter<SizeAdapter.ViewHolder> {
    private ArrayList<String> sizes; // Danh sách kích thước
    private int selectedSizePosition = -1; // Lưu trạng thái kích thước đã chọn
    private final OnSizeClickListener listener;
    private Context context;

    public interface OnSizeClickListener {
        void onSizeSelected(String size);
    }

    public SizeAdapter(ArrayList<String> sizes, OnSizeClickListener listener) {
        this.sizes = sizes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_size, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String size = sizes.get(position);
        holder.sizeText.setText(size);

        // Kiểm tra nếu size đã được chọn
        if (selectedSizePosition == position) {
            holder.sizeText.setBackgroundResource(R.drawable.blue_bg); // Thay đổi nền khi chọn
            holder.sizeText.setTextColor(context.getResources().getColor(R.color.white)); // Màu chữ khi chọn
        } else {
            holder.sizeText.setBackgroundResource(R.drawable.stoke_bg); // Nền mặc định
            holder.sizeText.setTextColor(context.getResources().getColor(R.color.black)); // Màu chữ mặc định
        }

        // Khi người dùng click vào một kích thước
        holder.itemView.setOnClickListener(view -> {
            selectedSizePosition = position; // Lưu trạng thái kích thước được chọn
            listener.onSizeSelected(size); // Gửi kích thước đã chọn về Activity hoặc Fragment
            notifyDataSetChanged(); // Cập nhật lại RecyclerView
        });
    }

    @Override
    public int getItemCount() {
        return sizes.size(); // Trả về số lượng kích thước trong danh sách
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView sizeText;

        public ViewHolder(View itemView) {
            super(itemView);
            sizeText = itemView.findViewById(R.id.sizeText);
        }
    }

    // Phương thức để reset lại lựa chọn kích thước
    public void resetSelection() {
        selectedSizePosition = -1;
        notifyDataSetChanged();
    }
}
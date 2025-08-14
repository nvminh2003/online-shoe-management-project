package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.CategoryModel;
import com.example.prm392_onlineshoemanagement.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private List<CategoryModel> items;
    private Context context;
    private int selectedCategoryId = -1; // Lưu trạng thái danh mục đã chọn
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryModel category);
    }

    public CategoryAdapter(List<CategoryModel> items, OnCategoryClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel category = items.get(position);

        holder.titleTxt.setText(category.getTitle());

        // Thay đổi background dựa trên trạng thái được chọn
        if (selectedCategoryId == category.getId()) {
            holder.itemView.setBackgroundResource(R.drawable.blue_bg);
            holder.titleTxt.setTextColor(context.getResources().getColor(R.color.brown));
        } else {
            holder.itemView.setBackgroundResource(R.drawable.stoke_bg);
            holder.titleTxt.setTextColor(context.getResources().getColor(R.color.black));
        }

        holder.itemView.setOnClickListener(view -> {
            selectedCategoryId = category.getId();
            listener.onCategoryClick(category);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTxt = itemView.findViewById(R.id.titleTxt);
        }
    }

    // Phương thức reset khi nhấn "All"
    public void resetSelection() {
        selectedCategoryId = -1;
        notifyDataSetChanged();
    }
}
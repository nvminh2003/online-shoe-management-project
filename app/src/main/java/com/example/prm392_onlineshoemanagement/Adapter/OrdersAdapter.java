package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

//import com.example.prm392_onlineshoemanagement.Model.OrderDetail;
import com.example.prm392_onlineshoemanagement.Activity.OrderDetailActivity;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.example.prm392_onlineshoemanagement.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {
    private List<OrderModel> orders;

    public OrdersAdapter(List<OrderModel> orders) {
        this.orders = orders;
    }

    @Override
    public OrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_orders, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(OrderViewHolder holder, int position) {
        OrderModel order = orders.get(position);
        holder.orderDateTextView.setText(order.getOrderDate());
        holder.statusTextView.setText(order.getStatus());
        DecimalFormat df = new DecimalFormat("#,###");
        holder.totalPriceTextView.setText(df.format(order.getTotal()) + " VNĐ");

        holder.viewDetailBtn.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderDateTextView, statusTextView, totalPriceTextView;
        Button viewDetailBtn;

        public OrderViewHolder(View itemView) {
            super(itemView);
            orderDateTextView = itemView.findViewById(R.id.orderDateTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
            totalPriceTextView = itemView.findViewById(R.id.totalPriceTextView);
            viewDetailBtn = itemView.findViewById(R.id.viewDetailBtn);
        }
    }
}
package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Activity.AdminOrderDetailActivity;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdminAdapter extends RecyclerView.Adapter<OrderAdminAdapter.OrderAdminViewHolder> {
    private List<OrderModel> orderList;
    private List<OrderDetailModel> orderDetailList;
    private OnOrderActionListener actionListener;

    // Constructor

    public OrderAdminAdapter(List<OrderModel> orderList, List<OrderDetailModel> listDetails, OnOrderActionListener listener) {
        this.orderList = orderList;
        this.orderDetailList = listDetails;
        this.actionListener = listener;
    }

    @NonNull
    @Override
    public OrderAdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_don_hang, parent, false);
        return new OrderAdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderAdminViewHolder holder, int position) {
        OrderModel order = orderList.get(position);

        // Hiển thị thông tin đơn hàng
        holder.txtMaHoaDon.setText("Mã hóa đơn: #" + order.getOrderId());
        holder.txtNgayTao.setText("Ngày tạo: " + order.getOrderDate());
        holder.txtDiaChiNhan.setText("Địa chỉ: " + order.getAddress());
        holder.txtTrangThai.setText("Trạng thái: " + order.getStatus());
        holder.txtTongTien.setText("Tổng tiền: " + NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(order.getTotal()) + "đ");

        String status = order.getStatus();
        if ("Shipping".equalsIgnoreCase(status)) {
            holder.btnHuy.setVisibility(View.VISIBLE);
            holder.btnHoanThanh.setVisibility(View.VISIBLE);
            holder.btnXemChiTiet.setVisibility(View.VISIBLE);
        } else {
            holder.btnHuy.setVisibility(View.GONE);
            holder.btnHoanThanh.setVisibility(View.GONE);
            holder.btnXemChiTiet.setVisibility(View.VISIBLE);
        }



        holder.btnHuy.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onCancelOrder(order.getOrderId());

                DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders")
                        .child(order.getOrderId());

                orderRef.child("status").setValue("Cancelled")
                        .addOnSuccessListener(aVoid -> {
                            order.setStatus("Cancelled");
                            notifyDataSetChanged();
                            Toast.makeText(v.getContext(), "Đơn hàng #" + order.getOrderId() + " đã bị hủy", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(v.getContext(), "Lỗi khi hủy đơn hàng", Toast.LENGTH_SHORT).show();
                        });
            }
        });


        holder.btnHoanThanh.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onCompleteOrder(order.getOrderId());

                DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders")
                        .child(order.getOrderId());

                orderRef.child("status").setValue("Completed")
                        .addOnSuccessListener(aVoid -> {
                            order.setStatus("Completed");
                            notifyDataSetChanged();
                            Toast.makeText(v.getContext(), "Đã hoàn thành đơn #" + order.getOrderId(), Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(v.getContext(), "Lỗi khi hoàn thành đơn hàng", Toast.LENGTH_SHORT).show();
                        });
            }
        });


        holder.btnXemChiTiet.setOnClickListener(v -> {
            ArrayList<OrderDetailModel> selectedOrderDetails = new ArrayList<>();
            for (OrderDetailModel detail : orderDetailList) {
                if (detail.getOrderId().equals(order.getOrderId())) {
                    selectedOrderDetails.add(detail);
                }
            }

            Intent intent = new Intent(v.getContext(), AdminOrderDetailActivity.class);
            intent.putExtra("order_id", order.getOrderId());
            intent.putExtra("customer_name", order.getName());
            intent.putExtra("address", order.getAddress());
            intent.putExtra("total", order.getTotal());
            intent.putExtra("order_details", selectedOrderDetails);

            v.getContext().startActivity(intent);
        });


    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    private List<OrderDetailModel> getOrderDetailById(String orderId) {
        List<OrderDetailModel> matchingDetails = new ArrayList<>();
        for (OrderDetailModel detail : orderDetailList) {
            if (detail.getOrderId().equals(orderId)) {
                matchingDetails.add(detail);
            }
        }
        return matchingDetails;
    }

    // ViewHolder cho OrderAdmin
    public static class OrderAdminViewHolder extends RecyclerView.ViewHolder {
        TextView txtMaHoaDon, txtNgayTao, txtDiaChiNhan, txtTrangThai, txtTongTien;
        Button btnHuy, btnHoanThanh, btnXemChiTiet;

        public OrderAdminViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMaHoaDon = itemView.findViewById(R.id.txtMaHoaDon);
            txtNgayTao = itemView.findViewById(R.id.txtNgayTao);
            txtDiaChiNhan = itemView.findViewById(R.id.txtDiaChiNhan);
            txtTrangThai = itemView.findViewById(R.id.txtTrangThai);
            txtTongTien = itemView.findViewById(R.id.txtTongTien);
            btnHuy = itemView.findViewById(R.id.btnHuy);
            btnHoanThanh = itemView.findViewById(R.id.btnHoanThanh);
            btnXemChiTiet = itemView.findViewById(R.id.btnXemChiTiet);
        }
    }

    public interface OnOrderActionListener {
        void onCancelOrder(String orderId);
        void onCompleteOrder(String orderId);

    }
}
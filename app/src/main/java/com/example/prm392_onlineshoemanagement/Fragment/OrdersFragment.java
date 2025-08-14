package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.OrderAdminAdapter;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {
    private RecyclerView rvOrders;
    private OrderAdminAdapter orderAdminAdapter;
    private List<OrderModel> orderList;
    private List<OrderDetailModel> orderDetailList;
    private DatabaseReference orderRef, orderDetailRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        rvOrders = view.findViewById(R.id.danhSachDonHang);
        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));

        orderList = new ArrayList<>();
        orderDetailList = new ArrayList<>();
        orderAdminAdapter = new OrderAdminAdapter(orderList, orderDetailList, new OrderAdminAdapter.OnOrderActionListener() {
            @Override
            public void onCancelOrder(String orderId) {

            }

            @Override
            public void onCompleteOrder(String orderId) {

            }

        });
        rvOrders.setAdapter(orderAdminAdapter);

        orderRef = FirebaseDatabase.getInstance().getReference("Orders");
        orderDetailRef = FirebaseDatabase.getInstance().getReference("OrderDetails");

        loadOrders();

        return view;
    }

    private void loadOrders() {
        orderRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderList.clear();
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    OrderModel order = orderSnapshot.getValue(OrderModel.class);
                    if (order != null) {
                        order.setOrderId(orderSnapshot.getKey());
                        orderList.add(order);
                    } else {
                        Log.e("OrdersFragment", "Lỗi: Đơn hàng null hoặc không đúng định dạng");
                    }
                }
                Log.d("OrdersFragment", "Tổng số đơn hàng: " + orderList.size());
                if (orderAdminAdapter != null) {
                    orderAdminAdapter.notifyDataSetChanged();
                }
                loadOrderDetails();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("OrdersFragment", "Lỗi tải đơn hàng: " + error.getMessage());
            }
        });
    }


    private void loadOrderDetails() {
        orderDetailRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderDetailList.clear();
                for (DataSnapshot detailSnapshot : snapshot.getChildren()) {
                    try {
                        OrderDetailModel orderDetail = detailSnapshot.getValue(OrderDetailModel.class);
                        if (orderDetail != null) {
                            orderDetailList.add(orderDetail);
                        }
                    } catch (Exception e) {
                        Log.e("OrdersFragment", "Lỗi khi chuyển đổi dữ liệu: " + e.getMessage());
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("OrdersFragment", "Lỗi tải chi tiết đơn hàng: " + error.getMessage());
            }
        });
    }
}

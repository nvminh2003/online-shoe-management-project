package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.AdminOrderDetailAdapter;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.R;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import android.util.Log;

public class AdminOrderDetailActivity extends AppCompatActivity {
    private TextView txtMaDonHang, txtNguoiNhan, txtDiaChiNguoiNhan, txtTongTien;
    private RecyclerView rvSanPham;
    private AdminOrderDetailAdapter adapter;
    private List<OrderDetailModel> orderDetailList;
    private String orderId; // Không gán mặc định nữa
    private List<String> productNames = new ArrayList<>();
    private List<String> sizeNames = new ArrayList<>();
    private List<String> colorNames = new ArrayList<>();
    private List<String> productImages = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_order_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Lấy orderId từ Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("order_id")) {
            orderId = intent.getStringExtra("order_id");
        } else {
            Log.e("AdminOrderDetail", "Không có order_id trong Intent!");
            Toast.makeText(this, "Không tìm thấy mã đơn hàng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d("AdminOrderDetail", "orderId: " + orderId); // Log orderId ra Logcat

        // Ánh xạ view
        txtMaDonHang = findViewById(R.id.txtMaDonHang);
        txtNguoiNhan = findViewById(R.id.txtNguoiNhan);
        txtDiaChiNguoiNhan = findViewById(R.id.txtDiaChiNguoiNhan);
        txtTongTien = findViewById(R.id.txtTongTien);
        rvSanPham = findViewById(R.id.rvSanPham);

        // Lấy dữ liệu từ Firebase
        loadOrderData();
        loadOrderDetails();
    }

    private void loadOrderData() {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders").child(orderId);
        orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                OrderModel order = snapshot.getValue(OrderModel.class);
                if (order != null) {
                    txtMaDonHang.setText("Mã hóa đơn: #" + order.getOrderId());
                    txtNguoiNhan.setText("Người nhận: " + order.getName());
                    txtDiaChiNguoiNhan.setText("Địa chỉ: " + order.getAddress());
                    txtTongTien.setText(String.format("Tổng tiền: %,.0f VNĐ", order.getTotal()));
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(AdminOrderDetailActivity.this, "Error loading order data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrderDetails() {
        DatabaseReference orderDetailRef = FirebaseDatabase.getInstance().getReference("OrderDetails");
        orderDetailRef.orderByChild("orderId").equalTo(orderId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        orderDetailList = new ArrayList<>();
                        productNames.clear();
                        sizeNames.clear();
                        colorNames.clear();
                        productImages.clear();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            OrderDetailModel orderDetail = dataSnapshot.getValue(OrderDetailModel.class);
                            if (orderDetail != null) {
                                orderDetailList.add(orderDetail);
                                fetchDisplayInfo(orderDetail);
                            }
                        }
                        // Khởi tạo adapter với các list mới
                        adapter = new AdminOrderDetailAdapter(orderDetailList, productNames, sizeNames, colorNames, productImages);
                        rvSanPham.setLayoutManager(new LinearLayoutManager(AdminOrderDetailActivity.this));
                        rvSanPham.setAdapter(adapter);
                    }
                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(AdminOrderDetailActivity.this, "Error loading order details", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Hàm lấy thông tin hiển thị (tên sản phẩm, size, màu, ảnh) cho từng OrderDetailModel
    private void fetchDisplayInfo(OrderDetailModel orderDetail) {
        DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor")
                .child(String.valueOf(orderDetail.getProductsizeColorId()));
        pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel psc = snapshot.getValue(com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel.class);
                if (psc != null) {
                    // Lấy tên sản phẩm và ảnh sản phẩm
                    fetchProductNameAndImage(psc.getProductId(), (productName, imageUrl) -> {
                        // Lấy tên size
                        fetchSizeName(psc.getSizeId(), sizeName -> {
                            // Lấy tên màu
                            fetchColorName(psc.getColorId(), colorName -> {
                                productNames.add(productName);
                                sizeNames.add(sizeName);
                                colorNames.add(colorName);
                                productImages.add(imageUrl);
                                if (adapter != null) adapter.notifyDataSetChanged();
                            });
                        });
                    });
                }
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Hàm lấy tên sản phẩm và url ảnh đầu tiên của sản phẩm
    private void fetchProductNameAndImage(int productId, final OnProductFetched callback) {
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product")
                .child(String.valueOf(productId));
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                String imageUrl = "";
                com.example.prm392_onlineshoemanagement.Model.ProductModel product = snapshot.getValue(com.example.prm392_onlineshoemanagement.Model.ProductModel.class);
                if (product != null) {
                    name = product.getTitle();
                    if (product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
                        imageUrl = product.getPicUrl().get(0);
                    }
                }
                callback.onFetched(name, imageUrl);
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Interface callback cho hàm lấy tên và ảnh sản phẩm
    interface OnProductFetched {
        void onFetched(String name, String imageUrl);
    }

    // Hàm lấy tên size dựa vào sizeId
    private void fetchSizeName(int sizeId, final OnNameFetched callback) {
        DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size")
                .child(String.valueOf(sizeId));
        sizeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                com.example.prm392_onlineshoemanagement.Model.SizeModel size = snapshot.getValue(com.example.prm392_onlineshoemanagement.Model.SizeModel.class);
                if (size != null) name = String.valueOf(size.getValue());
                callback.onFetched(name);
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Hàm lấy tên màu dựa vào colorId
    private void fetchColorName(int colorId, final OnNameFetched callback) {
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors")
                .child(String.valueOf(colorId));
        colorRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                com.example.prm392_onlineshoemanagement.Model.ColorModel color = snapshot.getValue(com.example.prm392_onlineshoemanagement.Model.ColorModel.class);
                if (color != null) name = color.getValue();
                callback.onFetched(name);
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Interface callback cho hàm lấy tên size, màu
    interface OnNameFetched {
        void onFetched(String name);
    }
}

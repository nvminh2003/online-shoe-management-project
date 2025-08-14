package com.example.prm392_onlineshoemanagement.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;

import com.example.prm392_onlineshoemanagement.Adapter.CheckoutItemAdapter;
import com.example.prm392_onlineshoemanagement.Model.CartModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;

public class CheckoutActivity extends AppCompatActivity {
    private RecyclerView cartRecyclerView;
    private CheckoutItemAdapter checkoutItemAdapter;
    private List<CartModel> cartItems = new ArrayList<>();
    private TextView totalPriceTxt, shippingFeeTxt, grandTotalTxt;
    private EditText recipientName, recipientPhone, recipientAddress;
    private RadioGroup paymentMethodGroup;
    private Button orderBtn;
    private double totalAmount;
    private double shippingFee;
    private ImageButton backBtn;

    // Bổ sung các map lưu thông tin chi tiết sản phẩm
    private Map<Integer, ProductSizeColorModel> pscMap = new HashMap<>();
    private Map<Integer, ProductModel> productMap = new HashMap<>();
    private Map<Integer, SizeModel> sizeMap = new HashMap<>();
    private Map<Integer, ColorModel> colorMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        backBtn = findViewById(R.id.backBtn);

        backBtn.setOnClickListener(v -> {
            onBackPressed();
        });

        cartRecyclerView = findViewById(R.id.cartRecyclerView);
        totalPriceTxt = findViewById(R.id.totalPrice);
        shippingFeeTxt = findViewById(R.id.shippingFee);
        grandTotalTxt = findViewById(R.id.grandTotal);
        recipientName = findViewById(R.id.recipientName);
        recipientPhone = findViewById(R.id.recipientPhone);
        recipientAddress = findViewById(R.id.recipientAddress);
        paymentMethodGroup = findViewById(R.id.paymentMethodGroup);
        orderBtn = findViewById(R.id.orderBtn);

        totalAmount = getIntent().getDoubleExtra("totalAmount", 0.00);
        // Free ship nếu tổng tiền >= 200000
        if (totalAmount >= 500000) {
            shippingFee = 0.0;
        } else {
            shippingFee = 30000.0;
        }
        DecimalFormat df = new DecimalFormat("#,###");
        totalPriceTxt.setText("Tổng tiền sản phẩm: " + df.format(totalAmount) + " đ");
        shippingFeeTxt.setText("Phí vận chuyển: " + (shippingFee == 0 ? "Miễn phí" : df.format(shippingFee) + " đ"));
        grandTotalTxt.setText("Tổng thanh toán: " + df.format(totalAmount + shippingFee) + " đ");

        // Load sản phẩm từ giỏ hàng
        loadCartData();

        orderBtn.setOnClickListener(v -> {
            String name = recipientName.getText().toString().trim();
            String phone = recipientPhone.getText().toString().trim();
            String address = recipientAddress.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(CheckoutActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            } else if (!phone.matches("^0\\d{9}$")) {
                Toast.makeText(CheckoutActivity.this, "Số điện thoại phải bắt đầu bằng 0 và đủ 10 chữ số!", Toast.LENGTH_SHORT).show();
            } else {
                processOrder(name, phone, address);
            }
        });
    }

    private void loadCartData() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference cartRef = FirebaseDatabase.getInstance().getReference("Cart").child(userId);

        // Khởi tạo adapter trước (tạm thời truyền null cho các map, sẽ cập nhật lại sau)
        checkoutItemAdapter = new CheckoutItemAdapter(cartItems, pscMap, productMap, sizeMap, colorMap);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartRecyclerView.setAdapter(checkoutItemAdapter);

        cartRef.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                cartItems.clear();
                pscMap.clear();
                productMap.clear();
                sizeMap.clear();
                colorMap.clear();

                for (com.google.firebase.database.DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    CartModel item = dataSnapshot.getValue(CartModel.class);
                    if (item != null) {
                        cartItems.add(item);
                        int pscId = item.getProductSizeColorId();
                        DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor").child(String.valueOf(pscId));
                        pscRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                            @Override
                            public void onDataChange(com.google.firebase.database.DataSnapshot snapshotPSC) {
                                ProductSizeColorModel psc = snapshotPSC.getValue(ProductSizeColorModel.class);
                                if (psc != null) {
                                    pscMap.put(pscId, psc);
                                    // Lấy Product
                                    int productId = psc.getProductId();
                                    DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product").child(String.valueOf(productId));
                                    productRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                        @Override
                                        public void onDataChange(com.google.firebase.database.DataSnapshot snapshotProduct) {
                                            ProductModel product = snapshotProduct.getValue(ProductModel.class);
                                            if (product != null) productMap.put(productId, product);
                                            checkoutItemAdapter.notifyDataSetChanged();
                                        }
                                        @Override public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                                    });
                                    // Lấy Size
                                    int sizeId = psc.getSizeId();
                                    DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size").child(String.valueOf(sizeId));
                                    sizeRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                        @Override
                                        public void onDataChange(com.google.firebase.database.DataSnapshot snapshotSize) {
                                            SizeModel size = snapshotSize.getValue(SizeModel.class);
                                            if (size != null) sizeMap.put(sizeId, size);
                                            checkoutItemAdapter.notifyDataSetChanged();
                                        }
                                        @Override public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                                    });
                                    // Lấy Color
                                    int colorId = psc.getColorId();
                                    DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors").child(String.valueOf(colorId));
                                    colorRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                        @Override
                                        public void onDataChange(com.google.firebase.database.DataSnapshot snapshotColor) {
                                            ColorModel color = snapshotColor.getValue(ColorModel.class);
                                            if (color != null) colorMap.put(colorId, color);
                                            checkoutItemAdapter.notifyDataSetChanged();
                                        }
                                        @Override public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                                    });
                                }
                            }
                            @Override public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                        });
                    }
                }
                checkoutItemAdapter.notifyDataSetChanged();
                updateCartTotal();
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                Toast.makeText(CheckoutActivity.this, "Error loading cart data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCartTotal() {
//        totalAmount = 0;
//        shippingFee = 1.00;
//        for (CartModel item : cartItems) {
//            totalAmount += item.getPrice() * item.getQuantity();
//        }
//        totalPriceTxt.setText("Total Price: $" + totalAmount);
//        grandTotalTxt.setText("Grand Total: $" + (totalAmount + shippingFee));
    }

    private void processOrder(String name, String phone, String address) {
        String paymentMethod = "Cash on Delivery";

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders");

        String orderId = orderRef.push().getKey();
        if (orderId != null) {
            OrderModel order = new OrderModel(orderId, address, name, getCurrentDate(), phone, "shipping", totalAmount + shippingFee, userId);

            // Lưu đơn hàng vào Firebase
            orderRef.child(orderId).setValue(order)
                    .addOnSuccessListener(aVoid -> {
                        saveOrderDetails(orderId);

                        // Trừ số lượng tồn kho cho từng sản phẩm
                        for (CartModel item : cartItems) {
                            int pscId = item.getProductSizeColorId();
                            int orderQuantity = item.getQuantity();
                            DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor").child(String.valueOf(pscId));
                            pscRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                @Override
                                public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                                    ProductSizeColorModel psc = snapshot.getValue(ProductSizeColorModel.class);
                                    if (psc != null) {
                                        int newQuantity = psc.getQuantity() - orderQuantity;
                                        if (newQuantity < 0) newQuantity = 0;
                                        pscRef.child("quantity").setValue(newQuantity);
                                    }
                                }
                                @Override
                                public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                            });
                        }

                        DatabaseReference cartRef = FirebaseDatabase.getInstance().getReference("Cart").child(userId);
                        cartRef.removeValue();

                        Toast.makeText(CheckoutActivity.this, "Đặt hàng thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(CheckoutActivity.this, "Đặt hàng thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void saveOrderDetails(String orderId) {
        DatabaseReference orderDetailRef = FirebaseDatabase.getInstance().getReference("OrderDetails");

        for (CartModel item : cartItems) {
            int pscId = item.getProductSizeColorId();
            ProductSizeColorModel psc = pscMap.get(pscId);
            ProductModel product = null;
            if (psc != null) {
                product = productMap.get(psc.getProductId());
            }
            // Lưu order detail chỉ với productsizeColorId, price, quantity
            OrderDetailModel orderDetail = new OrderDetailModel(
                orderId,
                pscId,
                product != null ? product.getPrice() : 0,
                item.getQuantity()
            );
            orderDetailRef.push().setValue(orderDetail);
        }
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }
}

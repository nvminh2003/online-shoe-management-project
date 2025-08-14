// Gói chứa lớp này
package com.example.prm392_onlineshoemanagement.Activity;

// Import các thư viện cần thiết
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.content.DialogInterface;
import android.widget.EditText;
import android.widget.RatingBar;
import com.example.prm392_onlineshoemanagement.Model.Review;
import com.google.firebase.auth.FirebaseAuth;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.OrderDetailAdapter;
import com.example.prm392_onlineshoemanagement.Model.OrderDetailModel;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.text.DecimalFormat;
import java.util.HashMap;

import java.util.ArrayList;
import java.util.List;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import android.content.Intent;

// Lớp hiển thị chi tiết đơn hàng
public class OrderDetailActivity extends AppCompatActivity {

    // Khai báo các biến giao diện và dữ liệu
    private RecyclerView orderDetailsRecyclerView; // Hiển thị danh sách chi tiết đơn hàng
    private OrderDetailAdapter orderDetailAdapter; // Adapter cho RecyclerView
    private TextView orderNameTextView, orderPhoneTextView, orderAddressTextView, orderDateTextView, orderStatusTextView, orderTotalTextView; // Các TextView hiển thị thông tin đơn hàng
    private ImageButton backBtn; // Nút quay lại
    private Button cancelBtn; // Nút hủy đơn hàng
    private List<OrderDetailModel> orderDetailList = new ArrayList<>(); // Danh sách chi tiết đơn hàng
    private List<String> productNames = new ArrayList<>(); // Danh sách tên sản phẩm
    private List<String> sizeNames = new ArrayList<>(); // Danh sách size
    private List<String> colorNames = new ArrayList<>(); // Danh sách màu
    private List<String> productImages = new ArrayList<>(); // Danh sách url ảnh sản phẩm
    private String orderId; // Mã đơn hàng
    private String orderStatus = "";
    // Thêm map lưu review theo orderDetailId
    private HashMap<String, Review> reviewMap = new HashMap<>();
    private static final int REQUEST_REVIEW = 1001;
    private List<String> orderDetailRowIds = new ArrayList<>(); // Danh sách key dòng OrderDetail

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail); // Gán layout cho activity

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide(); // Ẩn thanh action bar
        }

        // Ánh xạ các view từ layout
        backBtn = findViewById(R.id.backBtn); // Nút quay lại
        backBtn.setOnClickListener(v -> onBackPressed()); // Sự kiện click quay lại

        cancelBtn = findViewById(R.id.cancelBtn); // Nút hủy đơn
        cancelBtn.setOnClickListener(v -> showCancelDialog()); // Sự kiện click hủy đơn

        orderNameTextView = findViewById(R.id.orderNameTextView); // Tên khách hàng
        orderPhoneTextView = findViewById(R.id.orderPhoneTextView); // Số điện thoại
        orderAddressTextView = findViewById(R.id.orderAddressTextView); // Địa chỉ
        orderDateTextView = findViewById(R.id.orderDateTextView); // Ngày đặt hàng
        orderStatusTextView = findViewById(R.id.orderStatusTextView); // Trạng thái
        orderTotalTextView = findViewById(R.id.orderTotalTextView); // Tổng tiền
        orderDetailsRecyclerView = findViewById(R.id.orderDetailsRecyclerView); // RecyclerView chi tiết đơn

        orderDetailsRecyclerView.setLayoutManager(new LinearLayoutManager(this)); // Thiết lập layout dọc cho RecyclerView
        // Truyền thêm productImages vào adapter
        orderDetailAdapter = new OrderDetailAdapter(orderDetailList, productNames, sizeNames, colorNames, productImages, orderDetailRowIds); // Khởi tạo adapter
        orderDetailsRecyclerView.setAdapter(orderDetailAdapter); // Gán adapter cho RecyclerView

        // Lắng nghe sự kiện click nút đánh giá
        orderDetailAdapter.setOnRatingClickListener((orderDetail, position) -> {
            if ("completed".equalsIgnoreCase(orderStatus)) {
                String orderDetailRowId = orderDetailRowIds.size() > position ? orderDetailRowIds.get(position) : null;
                if (orderDetailRowId == null) return;
                Review existingReview = reviewMap.get(orderDetailRowId);
                if (existingReview != null) {
                    showReviewDialog(orderDetail, position, existingReview, orderDetailRowId);
                } else {
                    showReviewDialog(orderDetail, position, null, orderDetailRowId);
                }
            } else {
                Toast.makeText(this, "Chỉ có thể đánh giá khi đơn hàng đã hoàn thành!", Toast.LENGTH_SHORT).show();
            }
        });

        orderId = getIntent().getStringExtra("orderId");
        loadOrderData();
        loadOrderDetails();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_REVIEW) {
            // Reload lại chi tiết đơn hàng và review
            loadOrderDetails();
        }
    }

    // Hàm tải thông tin đơn hàng từ Firebase
    private void loadOrderData() {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders").child(orderId); // Tham chiếu đến node Orders/orderId

        orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                OrderModel order = snapshot.getValue(OrderModel.class); // Lấy dữ liệu đơn hàng
                if (order != null) {
                    orderNameTextView.setText("Tên khách hàng: " + order.getName()); // Hiển thị tên khách hàng
                    orderPhoneTextView.setText("Số điện thoại: " + order.getPhone()); // Hiển thị số điện thoại
                    orderAddressTextView.setText("Địa chỉ giao hàng: " + order.getAddress()); // Hiển thị địa chỉ
                    orderDateTextView.setText("Ngày đặt hàng: " + order.getOrderDate()); // Hiển thị ngày đặt
                    orderStatusTextView.setText("Trạng thái đơn hàng: " + order.getStatus()); // Hiển thị trạng thái
                    DecimalFormat formatter = new DecimalFormat("#,###");
                    String formattedTotal = formatter.format(order.getTotal());
                    orderTotalTextView.setText("Tổng tiền thanh toán: " + formattedTotal + " đ");

                    orderStatus = order.getStatus(); // Lưu trạng thái đơn hàng
                    if ("shipping".equals(order.getStatus())) { // Nếu trạng thái là shipping thì cho phép hủy
                        cancelBtn.setVisibility(View.VISIBLE);
                    } else {
                        cancelBtn.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(OrderDetailActivity.this, "Error loading order data", Toast.LENGTH_SHORT).show(); // Báo lỗi nếu có
            }
        });
    }

    // Hàm lấy danh sách chi tiết đơn hàng và gọi hàm lấy thông tin hiển thị cho từng sản phẩm
    private void loadOrderDetails() {
        DatabaseReference orderDetailRef = FirebaseDatabase.getInstance().getReference("OrderDetails"); // Tham chiếu đến node OrderDetails

        orderDetailRef.orderByChild("orderId").equalTo(orderId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        orderDetailList.clear(); // Xóa danh sách cũ
                        productNames.clear();
                        sizeNames.clear();
                        colorNames.clear();
                        productImages.clear(); // Xóa danh sách ảnh cũ
                        reviewMap.clear();
                        orderDetailRowIds.clear(); // Xóa danh sách key cũ
                        final ArrayList<String> orderDetailRowIdsForReview = new ArrayList<>();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            OrderDetailModel orderDetail = dataSnapshot.getValue(OrderDetailModel.class); // Lấy từng chi tiết đơn hàng
                            if (orderDetail != null) {
                                orderDetailList.add(orderDetail); // Thêm vào danh sách
                                String rowId = dataSnapshot.getKey();
                                orderDetailRowIds.add(rowId);
                                orderDetailRowIdsForReview.add(rowId);
                                fetchDisplayInfo(orderDetail); // Lấy thông tin hiển thị cho từng sản phẩm
                            }
                        }
                        // Sau khi lấy xong orderDetailList, kiểm tra review
                        checkReviewsForOrderDetails(orderDetailRowIdsForReview);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(OrderDetailActivity.this, "Error loading order details", Toast.LENGTH_SHORT).show(); // Báo lỗi nếu có
                    }
                });
    }

    // Kiểm tra review cho từng orderDetailId
    private void checkReviewsForOrderDetails(ArrayList<String> orderDetailRowIds) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            return; // Người dùng chưa đăng nhập, không cần kiểm tra
        }
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");

        // Dùng một map tạm thời để tránh thay đổi bất đồng bộ
        HashMap<String, Review> tempReviewMap = new HashMap<>();
        int totalIds = orderDetailRowIds.size();
        if (totalIds == 0) {
            reviewMap.clear();
            orderDetailAdapter.setReviewMap(new HashMap<>(reviewMap));
            orderDetailAdapter.notifyDataSetChanged();
            return;
        }

        final int[] checksCompleted = {0};

        for (String orderDetailRowId : orderDetailRowIds) {
            // Tạo key duy nhất cho review của user cho sản phẩm này
            String reviewKey = userId + "_" + orderDetailRowId;
            reviewRef.child(reviewKey).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Review review = snapshot.getValue(Review.class);
                        if (review != null) {
                            tempReviewMap.put(orderDetailRowId, review);
                        }
                    }

                    // Kiểm tra nếu tất cả các truy vấn đã hoàn tất
                    checksCompleted[0]++;
                    if (checksCompleted[0] == totalIds) {
                        reviewMap.clear();
                        reviewMap.putAll(tempReviewMap);
                        orderDetailAdapter.setReviewMap(new HashMap<>(reviewMap));
                        orderDetailAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    // Xử lý lỗi nếu cần
                    checksCompleted[0]++;
                    if (checksCompleted[0] == totalIds) {
                        reviewMap.clear();
                        reviewMap.putAll(tempReviewMap);
                        orderDetailAdapter.setReviewMap(new HashMap<>(reviewMap));
                        orderDetailAdapter.notifyDataSetChanged();
                    }
                }
            });
        }
    }

    // Hàm lấy thông tin hiển thị (tên sản phẩm, size, màu, ảnh) cho từng OrderDetailModel
    private void fetchDisplayInfo(OrderDetailModel orderDetail) {
        DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor")
                .child(String.valueOf(orderDetail.getProductsizeColorId())); // Tham chiếu đến ProductSizeColor theo id
        pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                ProductSizeColorModel psc = snapshot.getValue(ProductSizeColorModel.class); // Lấy thông tin ProductSizeColor
                if (psc != null) {
                    // Lấy tên sản phẩm và ảnh sản phẩm
                    fetchProductNameAndImage(psc.getProductId(), (productName, imageUrl) -> {
                        // Lấy tên size
                        fetchSizeName(psc.getSizeId(), sizeName -> {
                            // Lấy tên màu
                            fetchColorName(psc.getColorId(), colorName -> {
                                productNames.add(productName); // Thêm tên sản phẩm
                                sizeNames.add(sizeName); // Thêm size
                                colorNames.add(colorName); // Thêm màu
                                productImages.add(imageUrl); // Thêm url ảnh vào danh sách
                                orderDetailAdapter.notifyDataSetChanged(); // Cập nhật adapter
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
                .child(String.valueOf(productId)); // Tham chiếu đến Product theo id
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                String imageUrl = "";
                ProductModel product = snapshot.getValue(ProductModel.class); // Lấy thông tin sản phẩm
                if (product != null) {
                    name = product.getTitle(); // Lấy tên sản phẩm
                    // Lấy ảnh đầu tiên trong danh sách picUrl nếu có
                    if (product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
                        imageUrl = product.getPicUrl().get(0); // Lấy url ảnh đầu tiên
                    }
                }
                callback.onFetched(name, imageUrl); // Trả về tên và ảnh qua callback
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Interface callback cho hàm lấy tên và ảnh sản phẩm
    interface OnProductFetched {
        void onFetched(String name, String imageUrl); // Hàm callback trả về tên và url ảnh
    }

    // Hàm lấy tên size dựa vào sizeId
    private void fetchSizeName(int sizeId, final OnNameFetched callback) {
        DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size")
                .child(String.valueOf(sizeId)); // Tham chiếu đến Size theo id
        sizeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                SizeModel size = snapshot.getValue(SizeModel.class); // Lấy thông tin size
                if (size != null) name = String.valueOf(size.getValue()); // Lấy giá trị size
                callback.onFetched(name); // Trả về tên size qua callback
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Hàm lấy tên màu dựa vào colorId
    private void fetchColorName(int colorId, final OnNameFetched callback) {
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors")
                .child(String.valueOf(colorId)); // Tham chiếu đến Colors theo id
        colorRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String name = "";
                ColorModel color = snapshot.getValue(ColorModel.class); // Lấy thông tin màu
                if (color != null) name = color.getValue(); // Lấy giá trị màu
                callback.onFetched(name); // Trả về tên màu qua callback
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    // Interface callback cho hàm lấy tên size, màu
    interface OnNameFetched {
        void onFetched(String name); // Hàm callback trả về tên
    }

    // Hiển thị dialog xác nhận hủy đơn hàng
    private void showCancelDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Are you sure you want to cancel your order?") // Tiêu đề dialog
                .setPositiveButton("Yes", (dialog, which) -> cancelOrder()) // Nếu chọn Yes thì gọi hàm hủy đơn
                .setNegativeButton("No", null) // Nếu chọn No thì đóng dialog
                .show();
    }

    // Hàm hủy đơn hàng (cập nhật trạng thái đơn hàng thành Cancelled)
    private void cancelOrder() {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders").child(orderId); // Tham chiếu đến đơn hàng

        orderRef.child("status").setValue("Cancelled") // Đặt trạng thái thành Cancelled
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(OrderDetailActivity.this, "Order cancelled successfully!", Toast.LENGTH_SHORT).show(); // Thông báo thành công
                    finish(); // Đóng activity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(OrderDetailActivity.this, "Failed to cancel order: " + e.getMessage(), Toast.LENGTH_SHORT).show(); // Thông báo lỗi
                });
    }

    // Hiển thị dialog đánh giá sản phẩm
    private void showReviewDialog(OrderDetailModel orderDetail, int position, Review existingReview, String orderDetailRowId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_review, null);
        builder.setView(dialogView);

        // Ánh xạ view trong dialog
        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        EditText commentEditText = dialogView.findViewById(R.id.commentEditText);
        Button submitButton = dialogView.findViewById(R.id.submitButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);

        // Hiển thị thông tin sản phẩm
        TextView nameTv = dialogView.findViewById(R.id.item_cart_name);
        TextView sizeTv = dialogView.findViewById(R.id.itemSize);
        TextView colorTv = dialogView.findViewById(R.id.itemColor);
        ImageView img = dialogView.findViewById(R.id.itemImage);

        // Set dữ liệu sản phẩm
        nameTv.setText(productNames.size() > position ? productNames.get(position) : "");
        sizeTv.setText(sizeNames.size() > position ? ("Kích cỡ: " + sizeNames.get(position)) : "");
        colorTv.setText(colorNames.size() > position ? ("Màu: " + colorNames.get(position)) : "");

        // Load ảnh sản phẩm
        if (productImages.size() > position && productImages.get(position) != null && !productImages.get(position).isEmpty()) {
            Glide.with(this).load(productImages.get(position)).into(img);
        } else {
            img.setImageResource(R.drawable.ic_avartar);
        }

        // Nếu có review cũ, hiển thị dữ liệu cũ
        if (existingReview != null) {
            ratingBar.setRating(existingReview.getRating());
            commentEditText.setText(existingReview.getComment());
            submitButton.setText("Cập nhật đánh giá");
        }

        AlertDialog dialog = builder.create();

        submitButton.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = commentEditText.getText().toString().trim();
            if (rating == 0) {
                Toast.makeText(this, "Vui lòng chọn số sao!", Toast.LENGTH_SHORT).show();
                return;
            }
            saveReview(orderDetail, rating, comment, orderDetailRowId);
            dialog.dismiss();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // Hàm lưu review
    private void saveReview(OrderDetailModel orderDetail, float rating, String comment, String orderDetailRowId) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đánh giá!", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor")
                .child(String.valueOf(orderDetail.getProductsizeColorId()));
        pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int tempProductId = -1;
                ProductSizeColorModel psc = snapshot.getValue(ProductSizeColorModel.class);
                if (psc != null) {
                    tempProductId = psc.getProductId();
                }
                final int finalProductId = tempProductId;
                if (finalProductId == -1) {
                    Toast.makeText(OrderDetailActivity.this, "Không xác định được sản phẩm!", Toast.LENGTH_SHORT).show();
                    return;
                }
                long timestamp = System.currentTimeMillis();
                Review review = new Review(userId, finalProductId, orderDetailRowId, rating, comment, timestamp);
                DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");
                String reviewKey = userId + "_" + orderDetailRowId;
                reviewRef.child(reviewKey).setValue(review)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(OrderDetailActivity.this, "Đánh giá thành công!", Toast.LENGTH_SHORT).show();
                        reviewMap.put(orderDetailRowId, review);
                        orderDetailAdapter.setReviewMap(new HashMap<>(reviewMap));
                        orderDetailAdapter.notifyDataSetChanged();
                        loadOrderDetails();
                        updateProductAverageRating(finalProductId);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(OrderDetailActivity.this, "Lưu đánh giá thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    });
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(OrderDetailActivity.this, "Không lấy được thông tin sản phẩm!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Hàm cập nhật rating trung bình cho sản phẩm
    private void updateProductAverageRating(int productId) {
        DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");
        reviewRef.orderByChild("productId").equalTo(productId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (!snapshot.exists()) return;
                    double total = 0;
                    int count = 0;
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Review review = data.getValue(Review.class);
                        if (review != null) {
                            total += review.getRating();
                            count++;
                        }
                    }
                    double avg = (count > 0) ? total / count : 0.0;
                    // Cập nhật vào Product
                    DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product").child(String.valueOf(productId));
                    productRef.child("rating").setValue(avg)
                        .addOnFailureListener(e -> {
                            Toast.makeText(OrderDetailActivity.this, "Cập nhật rating thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        });
                }
                @Override
                public void onCancelled(DatabaseError error) {
                    Toast.makeText(OrderDetailActivity.this, "Không thể cập nhật rating: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
}
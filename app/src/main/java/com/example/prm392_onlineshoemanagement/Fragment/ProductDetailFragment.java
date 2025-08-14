package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Adapter.ColorAdapter;
import com.example.prm392_onlineshoemanagement.Adapter.ReviewAdapter;
import com.example.prm392_onlineshoemanagement.Adapter.SizeAdapter;
import com.example.prm392_onlineshoemanagement.Model.CartModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.Review;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.WishlistModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashSet;
import android.util.Log;
import java.text.DecimalFormat;
import com.example.prm392_onlineshoemanagement.Fragment.CartFragment;

public class ProductDetailFragment extends Fragment {
    private static final String ARG_PRODUCT_ID = "productId";
    private int productId;

    // Các thành phần trong layout
    private ImageView productImage;
    private TextView titleTxt;
    private TextView priceTxt;
    private TextView descriptionTxt;
    private RecyclerView sizeList;
    private RecyclerView colorList;
    private ArrayList<SizeModel> availableSizes = new ArrayList<>();
    // Bỏ availableColors, chỉ giữ selectedColor để add to cart
    // private ArrayList<ColorModel> availableColors = new ArrayList<>();
    private SizeModel selectedSize = null;
    private ColorModel selectedColor = null;
    private ProductModel productDetail; // Lưu trữ sản phẩm trực tiếp
    private final DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product");
    private ArrayList<ProductSizeColorModel> sizeColorList = new ArrayList<>();
    private ArrayList<ColorModel> availableColors = new ArrayList<>();

    private RecyclerView reviewRecyclerView;
    private ReviewAdapter reviewAdapter;
    private ArrayList<Review> reviewList = new ArrayList<>();

    public static ProductDetailFragment newInstance(int productId) {
        ProductDetailFragment fragment = new ProductDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PRODUCT_ID, productId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //test
//        productId=5;
        if (getArguments() != null) {
            productId = getArguments().getInt(ARG_PRODUCT_ID);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Kết nối các thành phần trong layout
        ImageButton favBtn = view.findViewById(R.id.favBtn);
        ImageView backBtn = view.findViewById(R.id.backBtn);
        ImageButton cartBtn = view.findViewById(R.id.cartBtn); // Ánh xạ icon giỏ hàng
        productImage = view.findViewById(R.id.productImage);
        titleTxt = view.findViewById(R.id.titleTxt);
        priceTxt = view.findViewById(R.id.priceTxt);
        descriptionTxt = view.findViewById(R.id.descriptionTxt);
        sizeList = view.findViewById(R.id.sizeList);
        colorList = view.findViewById(R.id.colorList);
        Button addToCartBtn = view.findViewById(R.id.addToCartBtn);
        reviewRecyclerView = view.findViewById(R.id.reviewRecyclerView);

        // Sự kiện click icon giỏ hàng
        cartBtn.setOnClickListener(v -> {
            if (getActivity() != null) {
                // Chuyển sang CartFragment
                getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new CartFragment())
                    .addToBackStack(null)
                    .commit();

                // Cập nhật menu dưới
                android.view.View navView = getActivity().findViewById(R.id.bottom_navigation);
                if (navView instanceof com.google.android.material.bottomnavigation.BottomNavigationView) {
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = (com.google.android.material.bottomnavigation.BottomNavigationView) navView;
                    bottomNav.setSelectedItemId(R.id.nav_cart); // id của item "Giỏ hàng"
                }
            }
        });

        //test
        // Tải thông tin sản phẩm từ Firebase
        loadProductDetail(productId);

        // Xử lý sự kiện khi nhấn nút "Add to Cart"
        addToCartBtn.setOnClickListener(v -> {
            if (productDetail == null) {
                Toast.makeText(getContext(), "Unable to get product data", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedSize == null || selectedColor == null) {
                Toast.makeText(getContext(), "Please select size and color before adding to cart", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(getContext(), "You need to login to use the shopping cart", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tìm đúng ProductSizeColorModel
            final int productSizeColorId;
            {
                int tempId = -1;
                for (ProductSizeColorModel psc : sizeColorList) {
                    if (psc.getProductId() == productDetail.getId()
                            && psc.getSizeId() == selectedSize.getId()
                            && psc.getColorId() == selectedColor.getId()) {
                        tempId = psc.getId();
                        break;
                    }
                }
                productSizeColorId = tempId;
            }
            if (productSizeColorId == -1) {
                Toast.makeText(getContext(), "Không tìm thấy biến thể sản phẩm phù hợp!", Toast.LENGTH_SHORT).show();
                return;
            }

            final String userId = user.getUid();
            final String itemId = productSizeColorId + ""; // key cho cart là productSizeColorId
            DatabaseReference cartRef = FirebaseDatabase.getInstance().getReference("Cart");

            cartRef.child(userId).child(itemId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    // Lấy thông tin tồn kho của biến thể sản phẩm
                    ProductSizeColorModel selectedPSC = null;
                    for (ProductSizeColorModel psc : sizeColorList) {
                        if (psc.getId() == productSizeColorId) {
                            selectedPSC = psc;
                            break;
                        }
                    }
                    if (selectedPSC == null) {
                        Toast.makeText(getContext(), "Không tìm thấy thông tin tồn kho!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int stockQuantity = selectedPSC.getQuantity();
                    int cartQuantity = 0;
                    if (snapshot.exists()) {
                        CartModel existingItem = snapshot.getValue(CartModel.class);
                        if (existingItem != null) {
                            cartQuantity = existingItem.getQuantity();
                        }
                    }
                    if (cartQuantity >= stockQuantity) {
                        Toast.makeText(getContext(), "Số lượng trong kho chỉ còn " + stockQuantity + ", không thể thêm nữa!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshot.exists()) {
                        CartModel existingItem = snapshot.getValue(CartModel.class);
                        if (existingItem != null) {
                            int newQuantity = existingItem.getQuantity() + 1;
                            existingItem.setQuantity(newQuantity);
                            cartRef.child(userId).child(itemId).setValue(existingItem);
                            Toast.makeText(getContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        CartModel cartItem = new CartModel(productSizeColorId, userId, 1);
                        cartRef.child(userId).child(itemId).setValue(cartItem)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(getContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(getContext(), "Lỗi khi thêm vào giỏ hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getContext(), "Lỗi khi thêm vào giỏ hàng: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Xử lý sự kiện khi nhấn nút "Favorite"
        favBtn.setOnClickListener(v -> {
            if (productDetail == null) {
                Toast.makeText(getContext(), "Không thể lấy dữ liệu sản phẩm", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(getContext(), "Bạn cần đăng nhập để thêm vào wishlist", Toast.LENGTH_SHORT).show();
                return;
            }

            final int productId = productDetail.getId();
            final String userId = user.getUid();
            final String itemId = String.valueOf(productId);
            DatabaseReference wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist");

            wishlistRef.child(userId).child(itemId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // Đã có, xóa khỏi wishlist
                        wishlistRef.child(userId).child(itemId).removeValue()
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        favBtn.setImageResource(R.drawable.ic_fav_default);
                                        Toast.makeText(getContext(), "Sản phẩm đã bị bỏ ra khỏi wishlist", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(getContext(), "Lỗi khi xóa sản phẩm khỏi wishlist", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        // Thêm vào wishlist
                        WishlistModel wishlistModel = new WishlistModel(productId, userId);
                        wishlistRef.child(userId).child(itemId).setValue(wishlistModel)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        favBtn.setImageResource(R.drawable.ic_fav_red);
                                        Toast.makeText(getContext(), "Sản phẩm đã được thêm vào wishlist", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(getContext(), "Lỗi khi thêm sản phẩm vào wishlist", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getContext(), "Lỗi khi kiểm tra wishlist: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Xử lý sự kiện khi nhấn nút back
        backBtn.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        reviewAdapter = new ReviewAdapter(reviewList);
        reviewRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reviewRecyclerView.setAdapter(reviewAdapter);
    }

    // Tải thông tin sản phẩm từ Firebase
    private void loadProductDetail(int productId) {
        productRef.child(String.valueOf(productId)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    productDetail = snapshot.getValue(ProductModel.class);
                    if (productDetail != null) {
                        updateUI();
                        loadProductSizeColor(productDetail.getId());
                        loadReviews(productDetail.getId()); // Load review sau khi có productDetail
                    } else {
                        Toast.makeText(getContext(), "Dữ liệu sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi khi tải sản phẩm: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProductSizeColor(int productId) {
        DatabaseReference sizeColorRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
        // Lấy toàn bộ ProductSizeColor, không filter trên Firebase
        sizeColorRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sizeColorList.clear();
                HashSet<Integer> sizeIdSet = new HashSet<>();
                HashSet<Integer> colorIdSet = new HashSet<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ProductSizeColorModel model = data.getValue(ProductSizeColorModel.class);
                    if (model != null) {
                        Log.d("PSC_DEBUG", "ALL: id=" + model.getId() + ", productId=" + model.getProductId() + ", sizeId=" + model.getSizeId() + ", colorId=" + model.getColorId());
                        if (model.getProductId() == productId) {
                            sizeColorList.add(model);
                            sizeIdSet.add(model.getSizeId());
                            colorIdSet.add(model.getColorId());
                        }
                    }
                }
                availableSizes.clear();
                for (Integer sizeId : sizeIdSet) {
                    loadSizeModel(sizeId);
                }
                // Nếu muốn show list màu, bỏ comment dòng dưới:
//                 availableColors.clear();
//                 for (Integer colorId : colorIdSet) {
//                     loadColorModelForSelectedSize(colorId);
//                 }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi khi tải size/color: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleProductSizeColorSnapshot(DataSnapshot snapshot) {
        sizeColorList.clear();
        HashSet<Integer> sizeIdSet = new HashSet<>();
        HashSet<Integer> colorIdSet = new HashSet<>();
        for (DataSnapshot data : snapshot.getChildren()) {
            ProductSizeColorModel model = data.getValue(ProductSizeColorModel.class);
            if (model != null) {
                Log.d("PSC_DEBUG", "PSC id=" + model.getId() + ", productId=" + model.getProductId() + ", sizeId=" + model.getSizeId() + ", colorId=" + model.getColorId());
                sizeColorList.add(model);
                sizeIdSet.add(model.getSizeId());
                colorIdSet.add(model.getColorId());
            }
        }
        availableSizes.clear();
        for (Integer sizeId : sizeIdSet) {
            loadSizeModel(sizeId);
        }
        // Nếu muốn show list màu, bỏ comment dòng dưới:
//         availableColors.clear();
//         for (Integer colorId : colorIdSet) {
//             loadColorModelForSelectedSize(colorId);
//         }
    }

    private void updateAvailableSizesAndColors(Integer filterSizeId, Integer filterColorId) {
        HashSet<Integer> sizeIdSet = new HashSet<>();
        for (ProductSizeColorModel psc : sizeColorList) {
            if (filterColorId == null || psc.getColorId() == filterColorId) {
                sizeIdSet.add(psc.getSizeId());
            }
        }
        availableSizes.clear();
        for (Integer sizeId : sizeIdSet) {
            loadSizeModel(sizeId);
        }
    }

    private void loadSizeModel(int sizeId) {
        DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size");
        sizeRef.child(String.valueOf(sizeId)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                SizeModel size = snapshot.getValue(SizeModel.class);
                if (size != null) {
                    availableSizes.add(size);
                    setupSizeAdapter();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // Hàm mới: chỉ dùng khi chọn size
    private void loadColorModelForSelectedSize(int colorId) {
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors");
        colorRef.child(String.valueOf(colorId)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ColorModel color = snapshot.getValue(ColorModel.class);
                if (color != null) {
                    selectedColor = color;
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupSizeAdapter() {
        ArrayList<String> sizeValues = new ArrayList<>();
        for (SizeModel size : availableSizes) {
            sizeValues.add(String.valueOf(size.getValue()));
        }
        SizeAdapter sizeAdapter = new SizeAdapter(sizeValues, new SizeAdapter.OnSizeClickListener() {
            @Override
            public void onSizeSelected(String sizeValue) {
                for (SizeModel size : availableSizes) {
                    if (String.valueOf(size.getValue()).equals(sizeValue)) {
                        selectedSize = size;
                        updateAvailableColorsForSize(size.getId());
                        break;
                    }
                }
            }
        });
        sizeList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        sizeList.setAdapter(sizeAdapter);
    }

    private void updateAvailableColorsForSize(int sizeId) {
        HashSet<Integer> colorIdSet = new HashSet<>();
        for (ProductSizeColorModel psc : sizeColorList) {
            if (psc.getSizeId() == sizeId) {
                colorIdSet.add(psc.getColorId());
            }
        }
        availableColors.clear();
        for (Integer colorId : colorIdSet) {
            loadColorModelForColorList(colorId);
        }
    }

    private void loadColorModelForColorList(int colorId) {
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors");
        colorRef.child(String.valueOf(colorId)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ColorModel color = snapshot.getValue(ColorModel.class);
                if (color != null) {
                    availableColors.add(color);
                    setupColorAdapter();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupColorAdapter() {
        ColorAdapter colorAdapter = new ColorAdapter(availableColors, new ColorAdapter.OnColorClickListener() {
            @Override
            public void onColorSelected(ColorModel color) {
                selectedColor = color;
            }
        });
        colorList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        colorList.setAdapter(colorAdapter);
    }

    private void loadReviews(int productId) {
        DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("Reviews");
        reviewRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Review review = data.getValue(Review.class);
                    if (review != null && review.getProductId() == productId) {
                        reviewList.add(review);
                    }
                }
                reviewAdapter.notifyDataSetChanged();

                // Cập nhật số lượng review vào tiêu đề
                View rootView = getView();
                if (rootView != null) {
                    TextView reviewTitle = rootView.findViewById(R.id.review_title);
                    if (reviewTitle != null) {
                        reviewTitle.setText("Đánh giá sản phẩm (" + reviewList.size() + ")");
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi tải review", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Cập nhật giao diện dựa trên dữ liệu sản phẩm
    private void updateUI() {
        if (productDetail == null) return;

        // Hiển thị ảnh sản phẩm
        if (productDetail.getPicUrl() != null && !productDetail.getPicUrl().isEmpty()) {
            String firstImageUrl = productDetail.getPicUrl().get(0);
            Glide.with(getContext())
                    .load(firstImageUrl)
                    .into(productImage);
        }

        // Hiển thị tiêu đề và giá
        titleTxt.setText(productDetail.getTitle());
        // Format giá tiền
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(productDetail.getPrice()) + " đ";
        priceTxt.setText(formattedPrice);

        // Hiển thị mô tả sản phẩm
        descriptionTxt.setText(productDetail.getDescription());

        // Kiểm tra wishlist
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            String itemId = String.valueOf(productDetail.getId()); // Đúng là productId
            DatabaseReference wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist");

            wishlistRef.child(userId).child(itemId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    ImageButton favBtn = getView().findViewById(R.id.favBtn);
                    if (snapshot.exists()) {
                        favBtn.setImageResource(R.drawable.ic_fav_red);
                    } else {
                        favBtn.setImageResource(R.drawable.ic_fav_default);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getContext(), "Lỗi khi kiểm tra wishlist: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

//        // Hiển thị danh sách kích thước
//        if (productDetail.getSize() != null && !productDetail.getSize().isEmpty()) {
//            SizeAdapter sizeAdapter = new SizeAdapter(productDetail.getSize(), new SizeAdapter.OnSizeClickListener() {
//                @Override
//                public void onSizeSelected(String size) {
//                    selectedSize = size;
//                }
//            });
//            sizeList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//            sizeList.setAdapter(sizeAdapter);
//        }
    }
}
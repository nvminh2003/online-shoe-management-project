package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import com.example.prm392_onlineshoemanagement.Adapter.ProductAdapter;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import com.bumptech.glide.Glide;


public class ProductFragment extends Fragment {
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<ProductModel> productList;
    private DatabaseReference databaseReference;
    private FloatingActionButton fabAddProduct;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        productList = new ArrayList<>();
        adapter = new ProductAdapter(getContext(), productList,
                this::openUpdateProductFragment, // Xử lý Update
                this::confirmDeleteProduct, // Xử lý Delete
                this::showProductBottomSheet // Xử lý nhấn vào item mở detail product
        );

        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("Product");
        loadProductsFromFirebase();

        // FAB thêm sản phẩm
        fabAddProduct = view.findViewById(R.id.fab_add_product);
        fabAddProduct.setOnClickListener(v -> {
            CreateProductFragment createProductFragment = new CreateProductFragment();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container1, createProductFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }



    private void loadProductsFromFirebase() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        ProductModel product = dataSnapshot.getValue(ProductModel.class);
                        if (product != null) {
                            int id = Integer.parseInt(dataSnapshot.getKey());
                            product.setId(id);
                            //kiểm tra trạng thái xóa mềm
                            if (product.isDelete()) {
                                productList.add(product);
                            }
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Lỗi khi tải dữ liệu: " + error.getMessage());
            }
        });
    }


    //show detail sản phẩm//
    //Hiển thị chi tiết sản phẩm trong một hộp thoại dạng "bottom sheet"
    // — một giao diện trượt từ dưới lên.
    private void showProductBottomSheet(ProductModel product) {
        View view = getLayoutInflater().inflate(R.layout.modal_product_detail, null);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvDescription = view.findViewById(R.id.tvDescription);
        TextView tvPrice = view.findViewById(R.id.tvPrice);
        // Thay vì ViewPager2, dùng ImageView
        ImageView imageView = view.findViewById(R.id.imageViewProduct);

        tvTitle.setText(product.getTitle());
        tvDescription.setText(product.getDescription());
        tvPrice.setText("đ" + product.getPrice());

        ArrayList<String> imageUrls = product.getPicUrl();
        if (imageUrls != null && !imageUrls.isEmpty()) {
            // Sử dụng thư viện Glide để load ảnh đầu tiên
            Glide.with(getContext())
                .load(imageUrls.get(0))
                .into(imageView);
            imageView.setVisibility(View.VISIBLE);
        } else {
            imageView.setVisibility(View.GONE);
        }

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
        bottomSheetDialog.setContentView(view);
        bottomSheetDialog.setCancelable(true);
        bottomSheetDialog.show();
    }
    private void openUpdateProductFragment(ProductModel product) {
        UpdateProductFragment updateProductFragment = new UpdateProductFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("product", product);
        updateProductFragment.setArguments(bundle);
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container1, updateProductFragment)
                .addToBackStack(null)
                .commit();
    }

    private void confirmDeleteProduct(ProductModel product) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa sản phẩm: " + product.getTitle() + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Cập nhật isDelete của ProductModel thành false
                    databaseReference.child(String.valueOf(product.getId())).child("delete").setValue(false);

                    // Truy vấn ProductSizeColor và cập nhật isDelete thành false cho tất cả bản ghi có productId tương ứng
                    DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
                    pscRef.orderByChild("productId").equalTo(product.getId())
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                                    dataSnapshot.getRef().child("delete").setValue(false);
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Log.e("FirebaseError", "Lỗi khi cập nhật ProductSizeColor: " + error.getMessage());
                            }
                        });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

}

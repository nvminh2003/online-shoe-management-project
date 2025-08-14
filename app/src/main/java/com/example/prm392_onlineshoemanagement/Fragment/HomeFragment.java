package com.example.prm392_onlineshoemanagement.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;

import com.example.prm392_onlineshoemanagement.Activity.NotificationListActivity;
import com.example.prm392_onlineshoemanagement.Adapter.BannerAdapter;
import com.example.prm392_onlineshoemanagement.Adapter.CategoryAdapter;
import com.example.prm392_onlineshoemanagement.Adapter.RecommendAdapter;
import com.example.prm392_onlineshoemanagement.Model.BannerModel;
import com.example.prm392_onlineshoemanagement.Model.CategoryModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.databinding.FragmentHomeBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private final FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();

    // Dữ liệu và trạng thái từ HomeViewModel
    private ArrayList<ProductModel> allProducts = new ArrayList<>();
    private ArrayList<ProductModel> filteredProducts = new ArrayList<>();
    private int selectedCategory = -1;
    private boolean isFirstLoad = true;
    private boolean isShowingAll = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.imageView4.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotificationListActivity.class);
            startActivity(intent);
        });

        binding.fabMap.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.prm392_onlineshoemanagement.Activity.MapsActivity.class);
            startActivity(intent);
        });

        initCategory();
        initBanner();
        initRecommend();
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().toLowerCase();
                filteredProducts = new ArrayList<>();
                for (ProductModel product : allProducts) {
                    if (product.getTitle() != null && product.getTitle().toLowerCase().contains(keyword)) {
                        filteredProducts.add(product);
                    }
                }
                updateRecommendRecyclerView();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void initBanner() {
        binding.progressBarBanner.setVisibility(View.VISIBLE);
        DatabaseReference ref = firebaseDatabase.getReference("Banner");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                ArrayList<BannerModel> list = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    BannerModel item = childSnapshot.getValue(BannerModel.class);
                    if (item != null) list.add(item);
                }
                banners(list);
                binding.progressBarBanner.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle the error
                binding.progressBarBanner.setVisibility(View.GONE);
            }
        });
    }

    private void banners(ArrayList<BannerModel> bannerModels) {
        BannerAdapter adapter = new BannerAdapter(bannerModels, binding.viewpagerSlider);
        binding.viewpagerSlider.setAdapter(adapter);

        binding.viewpagerSlider.setClipToPadding(false);
        binding.viewpagerSlider.setClipChildren(false);
        binding.viewpagerSlider.setOffscreenPageLimit(3);

        if (binding.viewpagerSlider.getChildAt(0) != null) {
            binding.viewpagerSlider.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);
        }

        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(40));
        binding.viewpagerSlider.setPageTransformer(compositePageTransformer);
    }

    private void initCategory() {
        binding.progressBarBrand.setVisibility(View.VISIBLE);
        DatabaseReference ref = firebaseDatabase.getReference("Category");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                ArrayList<CategoryModel> list = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    CategoryModel item = childSnapshot.getValue(CategoryModel.class);
                    if (item != null) list.add(item);
                }
                CategoryAdapter categoryAdapter = new CategoryAdapter(list, HomeFragment.this::onCategorySelected);
                binding.ViewBrand.setLayoutManager(
                        new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                );
                binding.ViewBrand.setAdapter(categoryAdapter);
                binding.ViewBrand.setNestedScrollingEnabled(true);
                binding.progressBarBrand.setVisibility(View.GONE);

                // Khi nhấn "All", reset danh mục
                binding.btnAll.setOnClickListener(v -> {
                    filterProductsByCategory(-1);
                    categoryAdapter.resetSelection(); // Reset màu danh mục
                });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle the error
                binding.progressBarBrand.setVisibility(View.GONE);
            }
        });
    }

    private void initRecommend() {
        binding.progressBarProduct.setVisibility(View.VISIBLE);
        DatabaseReference ref = firebaseDatabase.getReference("Product");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                ArrayList<ProductModel> list = new ArrayList<>();
                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    ProductModel item = childSnapshot.getValue(ProductModel.class);
                    if (item != null) list.add(item);
                }
                allProducts = new ArrayList<>(list); // Lưu danh sách sản phẩm
                if (isFirstLoad) {
                    filterTopRatedProducts();
                    isFirstLoad = false;
                } else {
                    filteredProducts = new ArrayList<>(allProducts);
                    updateRecommendRecyclerView();
                }
                binding.progressBarProduct.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle the error
                binding.progressBarProduct.setVisibility(View.GONE);
            }
        });
    }

    private void updateRecommendRecyclerView() {
        if (binding == null) return; // Tránh crash nếu binding đã null
        binding.ViewProduct.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.ViewProduct.setAdapter(new RecommendAdapter(filteredProducts, requireActivity()));
        binding.ViewProduct.setNestedScrollingEnabled(false);
    }

    private void onCategorySelected(CategoryModel category) {
        if (category != null) {
            filterProductsByCategory(category.getId());
        }
    }

    private void filterProductsByCategory(int categoryId) {
        selectedCategory = categoryId;
        if (categoryId == -1) {
            if (isShowingAll) {
                filterTopRatedProducts();
            } else {
                filteredProducts = new ArrayList<>(allProducts); // Hiển thị tất cả sản phẩm
                updateRecommendRecyclerView();
            }
            isShowingAll = !isShowingAll; // Chuyển đổi trạng thái nút "All"
        } else {
            filteredProducts = allProducts.stream()
                    .filter(product -> product.getCategoryId() == categoryId)
                    .collect(Collectors.toCollection(ArrayList::new));
            updateRecommendRecyclerView();
            isShowingAll = false; // Reset trạng thái "All" khi chọn danh mục
        }
    }

    private void filterTopRatedProducts() {
        filteredProducts = allProducts.stream()
                .sorted((p1, p2) -> Double.compare(p2.getRating(), p1.getRating())) // Sắp xếp theo rating giảm dần
                .limit(4) // Giới hạn 2 sản phẩm
                .collect(Collectors.toCollection(ArrayList::new));
        updateRecommendRecyclerView();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

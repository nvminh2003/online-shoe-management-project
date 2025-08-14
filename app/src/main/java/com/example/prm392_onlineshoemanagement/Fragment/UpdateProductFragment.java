package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.prm392_onlineshoemanagement.Model.CategoryModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Adapter.ProductSizeColorInputAdapter;

public class UpdateProductFragment extends Fragment {
    private Spinner spCategory;
    private EditText etTitle, etDescription, etPrice, etPicUrl;
    private Button btnSave;
    private DatabaseReference productRef, categoryRef;
    private ProductModel productToUpdate;
    private List<CategoryModel> categoryList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private int selectedCategoryId = -1;

    // Thêm các biến cho nhập nhiều dòng size-color-quantity
    private androidx.recyclerview.widget.RecyclerView rvPSCInput;
    private Button btnAddPSCInput;
    private ArrayList<ProductSizeColorModel> pscInputList = new ArrayList<>();
    private ArrayList<SizeModel> sizeList = new ArrayList<>();
    private ArrayList<ColorModel> colorList = new ArrayList<>();
    private ProductSizeColorInputAdapter pscInputAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_update_product, container, false);

        // Ánh xạ UI
        spCategory = view.findViewById(R.id.spCategory);
        etTitle = view.findViewById(R.id.etTitle);
        etDescription = view.findViewById(R.id.etDescription);
        etPrice = view.findViewById(R.id.etPrice);
        etPicUrl = view.findViewById(R.id.etPicUrl);
        btnSave = view.findViewById(R.id.btnSave);
        rvPSCInput = view.findViewById(R.id.rvPSCInput);
        btnAddPSCInput = view.findViewById(R.id.btnAddPSCInput);

        productRef = FirebaseDatabase.getInstance().getReference("Product");
        categoryRef = FirebaseDatabase.getInstance().getReference("Category");

        // Cấu hình Spinner danh mục
        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, new ArrayList<>());
        spCategory.setAdapter(adapter);

        // Lấy danh sách danh mục từ Firebase
        loadCategories();

        // Nhận dữ liệu sản phẩm từ bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            productToUpdate = (ProductModel) bundle.getSerializable("product");
            if (productToUpdate != null) {
                displayProductDetails();
            }
        }

        // Xử lý chọn danh mục
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoryList.size()) {
                    selectedCategoryId = categoryList.get(position).getId();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Lấy danh sách size và color từ Firebase
        DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size");
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors");
        // Biến cờ để kiểm tra đã load xong size và color
        final boolean[] loaded = {false, false};
        Runnable tryLoadPSC = () -> {
            if (loaded[0] && loaded[1] && productToUpdate != null) {
                DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
                // Sửa: lấy toàn bộ node và filter thủ công theo productId
                pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        android.util.Log.d("UpdateProductFragment", "Filter PSC with productId=" + productToUpdate.getId());
                        pscInputList.clear();
                        for (DataSnapshot pscSnap : snapshot.getChildren()) {
                            ProductSizeColorModel psc = pscSnap.getValue(ProductSizeColorModel.class);
                            if (psc != null && psc.getProductId() == productToUpdate.getId()) {
                                pscInputList.add(psc);
                            }
                        }
                        android.util.Log.d("UpdateProductFragment", "PSC filtered list size: " + pscInputList.size());
                        for (ProductSizeColorModel psc : pscInputList) {
                            android.util.Log.d("UpdateProductFragment", "PSC: id=" + psc.getId() + ", sizeId=" + psc.getSizeId() + ", colorId=" + psc.getColorId() + ", quantity=" + psc.getQuantity());
                        }
                        // Nếu không có PSC nào thì thêm 1 dòng mặc định
                        if (pscInputList.isEmpty()) {
                            int defaultSizeId = sizeList.size() > 0 ? sizeList.get(0).getId() : -1;
                            int defaultColorId = colorList.size() > 0 ? colorList.get(0).getId() : -1;
                            pscInputList.add(new ProductSizeColorModel(0, productToUpdate.getId(), defaultSizeId, defaultColorId, 1));
                        }
                        setupPSCInputAdapter();

                        // DEBUG: Query toàn bộ ProductSizeColor và log ra từng bản ghi
                        DatabaseReference allPSCRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
                        allPSCRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                for (DataSnapshot pscSnap : snapshot.getChildren()) {
                                    android.util.Log.d("UpdateProductFragment", "ALL PSC: " + pscSnap.getKey() + " value: " + pscSnap.getValue());
                                    ProductSizeColorModel psc = pscSnap.getValue(ProductSizeColorModel.class);
                                    if (psc != null) {
                                        android.util.Log.d("UpdateProductFragment", "ALL PSC parsed: id=" + psc.getId() + ", productId=" + psc.getProductId() + ", sizeId=" + psc.getSizeId() + ", colorId=" + psc.getColorId() + ", quantity=" + psc.getQuantity());
                                    }
                                }
                            }
                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {}
                        });
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }
        };
        sizeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sizeList.clear();
                for (DataSnapshot sizeSnap : snapshot.getChildren()) {
                    SizeModel size = sizeSnap.getValue(SizeModel.class);
                    if (size != null) sizeList.add(size);
                }
                loaded[0] = true;
                setupPSCInputAdapter();
                tryLoadPSC.run();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        colorRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                colorList.clear();
                for (DataSnapshot colorSnap : snapshot.getChildren()) {
                    ColorModel color = colorSnap.getValue(ColorModel.class);
                    if (color != null) colorList.add(color);
                }
                loaded[1] = true;
                setupPSCInputAdapter();
                tryLoadPSC.run();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        // Nếu có productToUpdate thì load các dòng PSC từ Firebase
        // (Đoạn này đã được thay thế bởi logic đồng bộ ở trên)

        // Xử lý nút thêm dòng
        btnAddPSCInput.setOnClickListener(v -> {
            int defaultSizeId = sizeList.size() > 0 ? sizeList.get(0).getId() : -1;
            int defaultColorId = colorList.size() > 0 ? colorList.get(0).getId() : -1;
            pscInputList.add(new ProductSizeColorModel(0, productToUpdate != null ? productToUpdate.getId() : 0, defaultSizeId, defaultColorId, 1));
            if (pscInputAdapter != null) {
                pscInputAdapter.notifyItemInserted(pscInputList.size() - 1);
            }
        });

        // Xử lý lưu sản phẩm
        btnSave.setOnClickListener(v -> saveUpdateProduct());

        return view;
    }

    // Lấy danh sách danh mục từ Firebase
    private void loadCategories() {
        categoryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryList.clear();
                ArrayList<String> categoryTitles = new ArrayList<>();
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    CategoryModel category = categorySnapshot.getValue(CategoryModel.class);
                    if (category != null) {
                        categoryList.add(category);
                        categoryTitles.add(category.getTitle());
                    }
                }
                adapter.clear();
                adapter.addAll(categoryTitles);
                adapter.notifyDataSetChanged();
                setSelectedCategory();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi tải danh mục", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Hiển thị thông tin sản phẩm
    private void displayProductDetails() {
        etTitle.setText(productToUpdate.getTitle());
        etDescription.setText(productToUpdate.getDescription());
        etPrice.setText(String.valueOf(productToUpdate.getPrice()));
        
        // Hiển thị danh sách hình ảnh hiện có
        ArrayList<String> currentImages = productToUpdate.getPicUrl();
        if (currentImages != null && !currentImages.isEmpty()) {
            // Chuyển danh sách ảnh thành chuỗi phân cách bằng dấu phẩy
            StringBuilder imageUrls = new StringBuilder();
            for (int i = 0; i < currentImages.size(); i++) {
                if (i > 0) {
                    imageUrls.append(", ");
                }
                imageUrls.append(currentImages.get(i));
            }
            etPicUrl.setText(imageUrls.toString());
            
            // Hiển thị thông báo về số lượng ảnh hiện tại
            Toast.makeText(getContext(), "Sản phẩm hiện có " + currentImages.size() + " ảnh", Toast.LENGTH_SHORT).show();
        } else {
            // Nếu không có ảnh, hiển thị thông báo
            Toast.makeText(getContext(), "Sản phẩm chưa có ảnh nào", Toast.LENGTH_SHORT).show();
        }
        
        // Lưu ID danh mục để chọn sau khi tải danh sách danh mục
        selectedCategoryId = productToUpdate.getCategoryId();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private void setupPSCInputAdapter() {
        if (sizeList.isEmpty() || colorList.isEmpty()) return;
        if (pscInputAdapter == null) {
            if (pscInputList.isEmpty()) {
                int defaultSizeId = sizeList.get(0).getId();
                int defaultColorId = colorList.get(0).getId();
                pscInputList.add(new ProductSizeColorModel(0, productToUpdate != null ? productToUpdate.getId() : 0, defaultSizeId, defaultColorId, 1));
            }
            pscInputAdapter = new ProductSizeColorInputAdapter(pscInputList, sizeList, colorList, pos -> {
                // Khi ấn X: xóa khỏi list và nếu có id, xóa trên Firebase
                ProductSizeColorModel psc = pscInputList.get(pos);
                if (psc.getId() != 0) {
                    DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
                    pscRef.child(String.valueOf(psc.getId())).removeValue();
                }
                pscInputList.remove(pos);
                pscInputAdapter.notifyItemRemoved(pos);
            });
            rvPSCInput.setAdapter(pscInputAdapter);
            rvPSCInput.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        } else {
            pscInputAdapter.notifyDataSetChanged();
        }
    }

    private void saveUpdateProduct() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        boolean isValid = true;

        // Kiểm tra tên sản phẩm
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Tên sản phẩm không được để trống");
            isValid = false;
        } else if (title.length() > 200) {
            etTitle.setError("Tên sản phẩm không được quá 200 ký tự");
            isValid = false;
        } else {
            etTitle.setError(null);
        }

        double price = 0;
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Giá sản phẩm không được để trống");
            isValid = false;
        } else {
            try {
                price = Double.parseDouble(priceStr);
                // Bỏ ràng buộc giá không được quá 500 vì đã đổi sang tiền Việt Nam
                etPrice.setError(null);
            } catch (NumberFormatException e) {
                etPrice.setError("Giá sản phẩm phải là số hợp lệ");
                isValid = false;
            }
        }

        // Kiểm tra trùng lặp sizeId+colorId trong danh sách
        Set<String> uniqueKeys = new HashSet<>();
        boolean hasDuplicate = false;
        for (ProductSizeColorModel psc : pscInputList) {
            String key = psc.getSizeId() + "_" + psc.getColorId();
            if (uniqueKeys.contains(key)) {
                hasDuplicate = true;
                break;
            }
            uniqueKeys.add(key);
        }
        if (hasDuplicate) {
            Toast.makeText(getContext(), "Không được phép có 2 dòng trùng size và màu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValid) {
            return;
        }

        // Lấy vị trí danh mục được chọn
        int categoryPosition = spCategory.getSelectedItemPosition();
        int categoryIdInt = selectedCategoryId;

        // Tạo đối tượng ProductModel cập nhật
        ProductModel updatedProduct = new ProductModel();
        // Nếu đang cập nhật sản phẩm đã có, lấy id cũ, ngược lại gán id mặc định (ở đây là 0)
        int id = (productToUpdate != null) ? productToUpdate.getId() : 0;
        updatedProduct.setId(id);
        updatedProduct.setCategoryId(categoryIdInt);
        updatedProduct.setTitle(title);
        updatedProduct.setDescription(description);
        updatedProduct.setPrice(price);
//        updatedProduct.setSize(sizeArrayList);
        // Xử lý danh sách URL hình ảnh sản phẩm
        String productImageString = etPicUrl.getText().toString().trim();
        ArrayList<String> productImageList = new ArrayList<>();
        
        if (TextUtils.isEmpty(productImageString)) {
            etPicUrl.setError("Vui lòng nhập ít nhất 1 link ảnh cho sản phẩm");
            isValid = false;
        } else {
            String[] imageUrls = productImageString.split(",");
            for (String url : imageUrls) {
                String trimmedUrl = url.trim();
                if (!TextUtils.isEmpty(trimmedUrl)) {
                    // Kiểm tra URL hợp lệ (có thể là http hoặc https)
                    if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
                        // Kiểm tra thêm xem URL có chứa ít nhất một dấu chấm (để đảm bảo có domain)
                        if (trimmedUrl.contains(".")) {
                            productImageList.add(trimmedUrl);
                        } else {
                            etPicUrl.setError("URL ảnh không hợp lệ: " + trimmedUrl);
                            isValid = false;
                            break;
                        }
                    } else {
                        etPicUrl.setError("URL ảnh phải bắt đầu bằng http:// hoặc https://");
                        isValid = false;
                        break;
                    }
                }
            }
            // Kiểm tra có ít nhất 1 ảnh
            if (productImageList.isEmpty()) {
                etPicUrl.setError("Vui lòng nhập ít nhất 1 link ảnh hợp lệ");
                isValid = false;
            } else {
                etPicUrl.setError(null);
            }
        }
        
        updatedProduct.setPicUrl(productImageList);

        // Tìm node Product có id trùng, rồi update đúng node đó
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ProductModel p = dataSnapshot.getValue(ProductModel.class);
                    if (p != null && p.getId() == id) {
                        dataSnapshot.getRef().setValue(updatedProduct)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(getContext(), "Cập nhật sản phẩm thành công với " + productImageList.size() + " ảnh!", Toast.LENGTH_LONG).show();
                                    getParentFragmentManager().popBackStack();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(getContext(), "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                );
                        break;
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi cập nhật sản phẩm: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Cập nhật lại các bản ghi ProductSizeColorModel cho productId này
        DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
        pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                java.util.Map<Integer, DataSnapshot> oldPSCMap = new java.util.HashMap<>();
                java.util.Map<Integer, ProductSizeColorModel> oldPSCValueMap = new java.util.HashMap<>();
                int maxPSCId = 0;
                for (DataSnapshot pscSnap : snapshot.getChildren()) {
                    ProductSizeColorModel psc = pscSnap.getValue(ProductSizeColorModel.class);
                    if (psc != null) {
                        if (psc.getId() > maxPSCId) {
                            maxPSCId = psc.getId();
                        }
                        if (psc.getProductId() == productToUpdate.getId()) {
                            oldPSCMap.put(psc.getId(), pscSnap);
                            oldPSCValueMap.put(psc.getId(), psc);
                        }
                    }
                }
                for (ProductSizeColorModel pscInput : pscInputList) {
                    if (pscInput.getId() != 0 && oldPSCMap.containsKey(pscInput.getId())) {
                        ProductSizeColorModel oldPSC = oldPSCValueMap.get(pscInput.getId());
                        if (oldPSC.getSizeId() == pscInput.getSizeId() && oldPSC.getColorId() == pscInput.getColorId()) {
                            // Không đổi size/color, chỉ update quantity
                            DataSnapshot oldSnap = oldPSCMap.get(pscInput.getId());
                            oldSnap.getRef().child("quantity").setValue(pscInput.getQuantity());
                        } else {
                            // Đổi size hoặc color: xóa bản cũ, tạo mới
                            oldPSCMap.get(pscInput.getId()).getRef().removeValue();
                            int newId = ++maxPSCId;
                            ProductSizeColorModel newPSC = new ProductSizeColorModel();
                            newPSC.setId(newId);
                            newPSC.setProductId(productToUpdate.getId());
                            newPSC.setSizeId(pscInput.getSizeId());
                            newPSC.setColorId(pscInput.getColorId());
                            newPSC.setQuantity(pscInput.getQuantity());
                            pscRef.child(String.valueOf(newPSC.getId())).setValue(newPSC);
                        }
                    } else if (pscInput.getId() == 0) {
                        // Tạo mới trên Firebase
                        int newId = ++maxPSCId;
                        ProductSizeColorModel newPSC = new ProductSizeColorModel();
                        newPSC.setId(newId);
                        newPSC.setProductId(productToUpdate.getId());
                        newPSC.setSizeId(pscInput.getSizeId());
                        newPSC.setColorId(pscInput.getColorId());
                        newPSC.setQuantity(pscInput.getQuantity());
                        pscRef.child(String.valueOf(newPSC.getId())).setValue(newPSC);
                    }
                }
                Toast.makeText(getContext(), "Cập nhật sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                // getParentFragmentManager().popBackStack(); // Đã bỏ, không tự động đóng màn hình nữa
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi khi cập nhật ProductSizeColor!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Đặt danh mục được chọn dựa trên sản phẩm
    private void setSelectedCategory() {
        if (selectedCategoryId != -1) {
            for (int i = 0; i < categoryList.size(); i++) {
                if (categoryList.get(i).getId() == selectedCategoryId) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        }
    }
}

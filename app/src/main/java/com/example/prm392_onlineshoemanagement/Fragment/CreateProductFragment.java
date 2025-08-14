package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.ImageView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Activity.NotificationHelper;
import com.example.prm392_onlineshoemanagement.Adapter.SizeAdapter;
import com.example.prm392_onlineshoemanagement.Adapter.ColorAdapter;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;

import com.example.prm392_onlineshoemanagement.Model.CategoryModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Adapter.ProductSizeColorInputAdapter;


public class CreateProductFragment extends Fragment {

    private EditText etTitle, etDescription, etPrice, etPicUrl;
    private Button btnSave;
    private Spinner spCategory;
    private DatabaseReference databaseReference;
    private DatabaseReference categoryRef;
    private List<CategoryModel> categoryList;
    private ArrayAdapter<String> adapter;
    private ImageView backBtn;

    private RecyclerView rvPSCInput;
    private ProductSizeColorInputAdapter pscInputAdapter;
    private Button btnAddPSCInput;
    private List<ProductSizeColorModel> pscInputList = new ArrayList<>();

    private ArrayList<SizeModel> sizeList = new ArrayList<>();
    private ArrayList<ColorModel> colorList = new ArrayList<>();


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_create_product, container, false);

        spCategory = view.findViewById(R.id.spCategory);
        etTitle = view.findViewById(R.id.etTitle);
        etDescription = view.findViewById(R.id.etDescription);
        etPrice = view.findViewById(R.id.etPrice);
        etPicUrl = view.findViewById(R.id.etPicUrl);
        btnSave = view.findViewById(R.id.btnSave);

        databaseReference = FirebaseDatabase.getInstance().getReference("Product");
        categoryRef = FirebaseDatabase.getInstance().getReference("Category");

        // Khởi tạo danh sách danh mục
        categoryList = new ArrayList<>();
        List<String> categoryTitles = new ArrayList<>();
        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, categoryTitles);
        spCategory.setAdapter(adapter);

        backBtn = view.findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> requireActivity().onBackPressed());

        // Lấy danh sách danh mục từ Firebase
        categoryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryList.clear();
                List<String> categoryTitles = new ArrayList<>();
                
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    CategoryModel category = categorySnapshot.getValue(CategoryModel.class);
                    if (category != null) {
                        // Lưu document ID từ Firebase key
                        category.setDocumentId(categorySnapshot.getKey());
                        categoryList.add(category);
                        categoryTitles.add(category.getTitle());
                    }
                }
                
                adapter.clear();
                adapter.addAll(categoryTitles);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi tải danh mục", Toast.LENGTH_SHORT).show();
            }
        });

        rvPSCInput = view.findViewById(R.id.rvPSCInput);
        btnAddPSCInput = view.findViewById(R.id.btnAddPSCInput);
        // Lấy dữ liệu size và color từ Firebase trước khi khởi tạo adapter
        DatabaseReference sizeRef = FirebaseDatabase.getInstance().getReference("Size");
        DatabaseReference colorRef = FirebaseDatabase.getInstance().getReference("Colors");
        sizeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sizeList.clear();
                for (DataSnapshot sizeSnap : snapshot.getChildren()) {
                    SizeModel size = sizeSnap.getValue(SizeModel.class);
                    if (size != null) sizeList.add(size);
                }
                setupPSCInputAdapter();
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
                setupPSCInputAdapter();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        btnAddPSCInput.setOnClickListener(v -> {
            int defaultSizeId = sizeList.size() > 0 ? sizeList.get(0).getId() : -1;
            int defaultColorId = colorList.size() > 0 ? colorList.get(0).getId() : -1;
            // Cho phép add nhiều dòng, không kiểm tra trùng lặp ở đây
            pscInputList.add(new ProductSizeColorModel(0, 0, defaultSizeId, defaultColorId, 1));
            if (pscInputAdapter != null) {
                pscInputAdapter.notifyItemInserted(pscInputList.size() - 1);
            }
        });

        btnSave.setOnClickListener(v -> saveProduct());

        return view;

    }

    private void setupPSCInputAdapter() {
        if (sizeList.isEmpty() || colorList.isEmpty()) return;
        if (pscInputAdapter == null) {
            // Khởi tạo list với 1 dòng mặc định nếu rỗng
            if (pscInputList.isEmpty()) {
                int defaultSizeId = sizeList.get(0).getId();
                int defaultColorId = colorList.get(0).getId();
                pscInputList.add(new ProductSizeColorModel(0, 0, defaultSizeId, defaultColorId, 1));
            }
            pscInputAdapter = new ProductSizeColorInputAdapter(pscInputList, sizeList, colorList, pos -> {
                pscInputList.remove(pos);
                pscInputAdapter.notifyItemRemoved(pos);
            });
            rvPSCInput.setAdapter(pscInputAdapter);
            rvPSCInput.setLayoutManager(new LinearLayoutManager(getContext()));
        } else {
            pscInputAdapter.notifyDataSetChanged();
        }
    }

    private void saveProduct() {
        // Lấy dữ liệu từ các ô nhập liệu
        String productTitle = etTitle.getText().toString().trim();
        String productDescription = etDescription.getText().toString().trim();
        String productPriceString = etPrice.getText().toString().trim();
        String productImageString = etPicUrl.getText().toString().trim();
        boolean isValid = true;

        // Kiểm tra tên sản phẩm
        if (TextUtils.isEmpty(productTitle)) {
            etTitle.setError("Tên sản phẩm không được để trống");
            isValid = false;
        } else if (productTitle.length() > 200) {
            etTitle.setError("Tên sản phẩm không được quá 200 ký tự");
            isValid = false;
        } else {
            etTitle.setError(null);
        }

        // Kiểm tra giá sản phẩm
        double tempPrice = 0;
        if (TextUtils.isEmpty(productPriceString)) {
            etPrice.setError("Giá sản phẩm không được để trống");
            isValid = false;
        } else {
            try {
                tempPrice = Double.parseDouble(productPriceString);
                // Bỏ điều kiện kiểm tra giá nhỏ hơn 500 vì giá tính theo VNĐ
                etPrice.setError(null);
            } catch (NumberFormatException e) {
                etPrice.setError("Giá sản phẩm phải là số hợp lệ");
                isValid = false;
            }
        }

        // Xử lý danh sách URL hình ảnh sản phẩm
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

        // Validate các dòng PSC
        boolean validPSC = true;
        for (ProductSizeColorModel psc : pscInputList) {
            // Nếu chưa chọn gì thì lấy mặc định là id đầu tiên của list
            if (psc.getSizeId() <= 0 && sizeList.size() > 0) {
                psc.setSizeId(sizeList.get(0).getId());
            }
            if (psc.getColorId() <= 0 && colorList.size() > 0) {
                psc.setColorId(colorList.get(0).getId());
            }
            if (psc.getSizeId() <= 0 || psc.getColorId() <= 0 || psc.getQuantity() <= 0) {
                validPSC = false;
                break;
            }
        }
        if (!validPSC || pscInputList.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập đủ size, màu, số lượng cho từng dòng!", Toast.LENGTH_SHORT).show();
            return;
        }
        // Kiểm tra trùng lặp sizeId+colorId trong danh sách
        java.util.Set<String> uniqueKeys = new java.util.HashSet<>();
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
        // Nếu có lỗi validate thì dừng lại
        if (!isValid) {
            return;
        }

        // Đảm bảo productPrice là final và chỉ gán giá trị sau khi validate xong
        final double productPrice = tempPrice;

        // Lấy vị trí danh mục được chọn trong Spinner
        int selectedCategoryPosition = spCategory.getSelectedItemPosition();
        // Kiểm tra nếu chưa chọn danh mục
        if (selectedCategoryPosition < 0 || selectedCategoryPosition >= categoryList.size()) {
            Toast.makeText(getContext(), "Vui lòng chọn danh mục!", Toast.LENGTH_SHORT).show();
            return;
        }
        // Lấy id thực của danh mục từ danh sách
        int categoryId = categoryList.get(selectedCategoryPosition).getId();

        // Lấy danh sách sản phẩm hiện có để tìm id lớn nhất
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int maxProductId = 0;
                // Duyệt qua tất cả sản phẩm để tìm id lớn nhất
                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    ProductModel product = productSnapshot.getValue(ProductModel.class);
                    if (product != null && product.getId() > maxProductId) {
                        maxProductId = product.getId();
                    }
                }
                // Tạo id mới cho sản phẩm mới
                int newProductId = maxProductId + 1;

                // Tạo đối tượng ProductModel mới với đầy đủ thông tin
                ProductModel newProduct = new ProductModel();
                newProduct.setId(newProductId);
                newProduct.setCategoryId(categoryId);
                newProduct.setTitle(productTitle);
                newProduct.setDescription(productDescription);
                newProduct.setPrice(productPrice);
                newProduct.setPicUrl(productImageList);
                newProduct.setRating(0);

                // Lưu sản phẩm mới lên Firebase với key là id mới
                databaseReference.child(String.valueOf(newProductId)).setValue(newProduct)
                        .addOnSuccessListener(aVoid -> {
                            // Sau khi tạo product thành công, tạo nhiều ProductSizeColorModel
                            DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor");
                            pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    int maxPSCId = 0;
                                    for (DataSnapshot pscSnap : snapshot.getChildren()) {
                                        ProductSizeColorModel psc = pscSnap.getValue(ProductSizeColorModel.class);
                                        if (psc != null && psc.getId() > maxPSCId) {
                                            maxPSCId = psc.getId();
                                        }
                                    }
                                    // Lưu từng dòng PSC
                                    int nextPSCId = maxPSCId + 1;
                                    for (ProductSizeColorModel pscInput : pscInputList) {
                                        ProductSizeColorModel newPSC = new ProductSizeColorModel();
                                        newPSC.setId(nextPSCId++);
                                        newPSC.setProductId(newProductId);
                                        newPSC.setSizeId(pscInput.getSizeId());
                                        newPSC.setColorId(pscInput.getColorId());
                                        newPSC.setQuantity(pscInput.getQuantity());
                                        pscRef.child(String.valueOf(newPSC.getId())).setValue(newPSC);
                                    }
                                    NotificationHelper.addNotification("Có một sản phẩm mới được thêm!!", "Sản phẩm mới đã ra mắt!", productImageString);
                                    Toast.makeText(getContext(), "Tạo sản phẩm thành công với " + productImageList.size() + " ảnh!", Toast.LENGTH_LONG).show();
                                    getParentFragmentManager().popBackStack();


                                }
                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    Toast.makeText(getContext(), "Lỗi khi lấy dữ liệu ProductSizeColor!", Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(getContext(), "Tạo sản phẩm thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi khi lấy dữ liệu sản phẩm!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
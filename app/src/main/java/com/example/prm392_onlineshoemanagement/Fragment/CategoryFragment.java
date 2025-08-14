package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.CategoryAdapter;
import com.example.prm392_onlineshoemanagement.Model.CategoryModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CategoryFragment extends Fragment {
    private EditText etTitle;
    private Button btnAdd, btnUpdate, btnDelete;
    private RecyclerView rvCategories;
    private CategoryAdapter categoryAdapter;
    private List<CategoryModel> categoryList;
    private CategoryModel selectedCategory = null;
    private DatabaseReference databaseReference;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);
        // Initialize Firebase
        databaseReference = FirebaseDatabase.getInstance().getReference("Category");
        // Initialize views
        initViews(view);
        // Setup RecyclerView
        setupRecyclerView();
        // Setup click listeners
        setupClickListeners();
        // Load categories
        loadCategories();
        return view;
    }

    private void initViews(View view) {
        etTitle = view.findViewById(R.id.etTitle);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnUpdate = view.findViewById(R.id.btnUpdate);
        btnDelete = view.findViewById(R.id.btnDelete);
        rvCategories = view.findViewById(R.id.rvCategories);
    }

    private void setupRecyclerView() {
        categoryList = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(categoryList, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(CategoryModel category) {
                etTitle.setText(category.getTitle());
                selectedCategory = category;
            }
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupClickListeners() {
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCategory();
            }
        });
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateCategory();
            }
        });
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteCategory();
            }
        });
    }

    private void addCategory() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
            return;
        }
        if (title.length() > 100) {
            etTitle.setError("Tên danh mục không được quá 100 ký tự");
            return;
        }
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int newId = 0;
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    CategoryModel lastCategory = categorySnapshot.getValue(CategoryModel.class);
                    if (lastCategory != null) {
                        newId = Math.max(newId, lastCategory.getId() + 1);
                    }
                }
                CategoryModel newCategory = new CategoryModel();
                newCategory.setId(newId);
                newCategory.setTitle(title);
                String key = databaseReference.push().getKey();
                if (key != null) {
                    databaseReference.child(key).setValue(newCategory)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Thêm danh mục thành công", Toast.LENGTH_SHORT).show();
                                clearForm();
                            })
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Thêm thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi lấy dữ liệu danh mục", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCategory() {
        if (selectedCategory == null || selectedCategory.getDocumentId() == null) {
            Toast.makeText(getContext(), "Vui lòng chọn danh mục để cập nhật", Toast.LENGTH_SHORT).show();
            return;
        }
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
            return;
        }
        if (title.length() > 100) {
            etTitle.setError("Tên danh mục không được quá 100 ký tự");
            return;
        }
        CategoryModel updatedCategory = new CategoryModel();
        updatedCategory.setId(selectedCategory.getId());
        updatedCategory.setTitle(title);
        databaseReference.child(selectedCategory.getDocumentId()).setValue(updatedCategory)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Cập nhật danh mục thành công", Toast.LENGTH_SHORT).show();
                    clearForm();
                    selectedCategory = null;
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void deleteCategory() {
        if (selectedCategory == null) {
            Toast.makeText(getContext(), "Vui lòng chọn danh mục để xóa", Toast.LENGTH_SHORT).show();
            return;
        }
        databaseReference.orderByChild("id").equalTo(selectedCategory.getId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(getContext(), "Không tìm thấy danh mục", Toast.LENGTH_SHORT).show();
                    return;
                }
                String categoryKey = null;
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    categoryKey = categorySnapshot.getKey();
                    break;
                }
                if (categoryKey != null) {
                    databaseReference.child(categoryKey).removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Xóa danh mục thành công", Toast.LENGTH_SHORT).show();
                                clearForm();
                                loadCategories();
                                selectedCategory = null;
                            })
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Xóa thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi xóa: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCategories() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryList.clear();
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    CategoryModel category = categorySnapshot.getValue(CategoryModel.class);
                    if (category != null) {
                        category.setDocumentId(categorySnapshot.getKey());
                        categoryList.add(category);
                    }
                }
                categoryAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi tải danh mục: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearForm() {
        etTitle.setText("");
        selectedCategory = null;
    }
}
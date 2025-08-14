package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.R;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Consumer;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private Context context;
    private List<ProductModel> productList;
    private Consumer<ProductModel> onUpdateClicked; // Callback cho Update
    private Consumer<ProductModel> onDeleteClicked; // Callback cho Delete
    private Consumer<ProductModel> onItemClicked;   // Callback cho click vào item (không phải nút)

    public ProductAdapter(Context context, List<ProductModel> productList,
                          Consumer<ProductModel> onUpdateClicked,
                          Consumer<ProductModel> onDeleteClicked,
                          Consumer<ProductModel> onItemClicked) {
        this.context = context;
        this.productList = productList;
        this.onUpdateClicked = onUpdateClicked;
        this.onDeleteClicked = onDeleteClicked;
        this.onItemClicked = onItemClicked;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_admin, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductModel product = productList.get(position);

        // Hiển thị thông tin sản phẩm
        holder.productTitle.setText(product.getTitle());
        holder.productDescription.setText(product.getDescription());
        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.productPrice.setText("Giá: " + formatter.format((int) product.getPrice()) + " đ");

        if (product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
            Glide.with(context)
                    .load(product.getPicUrl().get(0)) // Lấy ảnh đầu tiên
                    .placeholder(android.R.drawable.ic_menu_gallery) // Ảnh placeholder mặc định
                    .into(holder.productImage);
        }

        // Sự kiện click vào item (trừ khi click vào Update hoặc Delete)
        holder.itemView.setOnClickListener(v -> {
            if (onItemClicked != null && v != holder.btnUpdate && v != holder.btnDelete) {
                onItemClicked.accept(product);
            }
        });

        // Sự kiện nhấn icon Update
        holder.btnUpdate.setOnClickListener(v -> {
            if (onUpdateClicked != null) {
                onUpdateClicked.accept(product); // Gọi callback Update
            }
        });

        // Sự kiện nhấn icon Delete
        holder.btnDelete.setOnClickListener(v -> {
            if (onDeleteClicked != null) {
                onDeleteClicked.accept(product); // Gọi callback Delete
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder để ánh xạ các thành phần giao diện
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productTitle, productDescription, productPrice;
        ImageView btnUpdate, btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productTitle = itemView.findViewById(R.id.productTitle);
            productDescription = itemView.findViewById(R.id.productDescription);
            productPrice = itemView.findViewById(R.id.productPrice);
            btnUpdate = itemView.findViewById(R.id.btnUpdate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

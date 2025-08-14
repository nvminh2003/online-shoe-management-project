package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.prm392_onlineshoemanagement.Model.CartModel;
import com.example.prm392_onlineshoemanagement.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;

public class CheckoutItemAdapter extends RecyclerView.Adapter<CheckoutItemAdapter.CheckoutViewHolder>{
    private List<CartModel> cartItems;
    private Map<Integer, ProductSizeColorModel> pscMap;
    private Map<Integer, ProductModel> productMap;
    private Map<Integer, SizeModel> sizeMap;
    private Map<Integer, ColorModel> colorMap;

    public CheckoutItemAdapter(List<CartModel> cartItems,
                              Map<Integer, ProductSizeColorModel> pscMap,
                              Map<Integer, ProductModel> productMap,
                              Map<Integer, SizeModel> sizeMap,
                              Map<Integer, ColorModel> colorMap) {
        this.cartItems = cartItems;
        this.pscMap = pscMap;
        this.productMap = productMap;
        this.sizeMap = sizeMap;
        this.colorMap = colorMap;
    }

    @NonNull
    @Override
    public CheckoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_checkout, parent, false);
        return new CheckoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckoutViewHolder holder, int position) {
        CartModel item = cartItems.get(position);
        int pscId = item.getProductSizeColorId();
        ProductSizeColorModel psc = pscMap.get(pscId);
        ProductModel product = null;
        SizeModel size = null;
        ColorModel color = null;
        if (psc != null) {
            product = productMap.get(psc.getProductId());
            size = sizeMap.get(psc.getSizeId());
            color = colorMap.get(psc.getColorId());
        }
        // Hiển thị ảnh sản phẩm
        if (product != null && product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getPicUrl().get(0))
                    .placeholder(R.drawable.ic_avartar)
                    .into(holder.itemImage);
        } else {
            holder.itemImage.setImageResource(R.drawable.ic_avartar);
        }
        // Hiển thị tên sản phẩm
        holder.itemCartName.setText(product != null ? product.getTitle() : "Tên sản phẩm");
        // Hiển thị size
        holder.itemSize.setText(size != null ? "Size: " + size.getValue() : "");
        // Hiển thị màu
        holder.itemColor.setText(color != null ? "   Màu: " + color.getValue() : "");
        // Hiển thị giá
        if (product != null) {
            DecimalFormat formatter = new DecimalFormat("#,###");
            String formattedPrice = formatter.format((int) product.getPrice()) + " đ";
            holder.itemCartPrice.setText(formattedPrice);
        } else {
            holder.itemCartPrice.setText("");
        }
        // Hiển thị số lượng
        holder.itemCartQuantity.setText(String.valueOf(item.getQuantity()));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CheckoutViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemCartName, itemSize, itemColor, itemCartPrice, itemCartQuantity;

        public CheckoutViewHolder(View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemCartName = itemView.findViewById(R.id.item_cart_name);
            itemSize = itemView.findViewById(R.id.itemSize);
            itemColor = itemView.findViewById(R.id.itemColor);
            itemCartPrice = itemView.findViewById(R.id.item_cart_price);
            itemCartQuantity = itemView.findViewById(R.id.item_cart_quantity);
        }
    }
}

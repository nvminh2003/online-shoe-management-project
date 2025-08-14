package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.CartModel;
import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.CartViewHolder> {
    private List<CartModel> cartItems;
    private OnCartItemInteractionListener listener;

    // Maps từ CartFragment
    private Map<Integer, ProductSizeColorModel> pscMap = new HashMap<>();
    private Map<Integer, ProductModel> productMap = new HashMap<>();
    private Map<Integer, SizeModel> sizeMap = new HashMap<>();
    private Map<Integer, ColorModel> colorMap = new HashMap<>();

    public interface OnCartItemInteractionListener {
        void onQuantityChanged(CartModel item, int quantity, int position);
        void onItemRemoved(CartModel item, int position);
    }

    public CartItemAdapter(List<CartModel> cartItems, OnCartItemInteractionListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    // Gọi từ CartFragment sau khi load đủ dữ liệu
    public void setData(List<CartModel> cartItems,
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
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartModel item = cartItems.get(position);
        int pscId = item.getProductSizeColorId();

        ProductSizeColorModel psc = pscMap.get(pscId);
        if (psc == null) return;

        ProductModel product = productMap.get(psc.getProductId());
        SizeModel size = sizeMap.get(psc.getSizeId());
        ColorModel color = colorMap.get(psc.getColorId());

        if (product != null) {
            holder.itemCartName.setText(product.getTitle());

            // Format giá tiền
            DecimalFormat formatter = new DecimalFormat("#,###");
            String formattedPrice = formatter.format(product.getPrice()) + " ₫";
            holder.itemCartPrice.setText(formattedPrice);

            if (product.getPicUrl() != null && !product.getPicUrl().isEmpty()) {
                Glide.with(holder.itemView.getContext())
                        .load(product.getPicUrl().get(0))
                        .placeholder(R.drawable.ic_avartar)
                        .into(holder.itemImage);
            }
        }


        // Hiển thị size và màu ở 2 TextView riêng biệt
        holder.itemSize.setText(size != null ? "Size: " + size.getValue() : "");
        holder.itemColor.setText(color != null ? "Màu: " + color.getValue() : "");

        holder.itemCartQuantity.setText(String.valueOf(item.getQuantity()));

        holder.itemCartPlus.setOnClickListener(v -> {
            if (psc != null) {
                int maxQuantity = psc.getQuantity();
                int newQuantity = item.getQuantity() + 1;
                if (newQuantity <= maxQuantity) {
                    listener.onQuantityChanged(item, newQuantity, holder.getAdapterPosition());
                } else {
                    Toast.makeText(holder.itemView.getContext(), "Số lượng tối đa trong kho là " + maxQuantity, Toast.LENGTH_SHORT).show();
                }
            }
        });

        holder.itemCartMinus.setOnClickListener(v -> {
            int newQuantity = item.getQuantity() - 1;
            if (newQuantity > 0) {
                listener.onQuantityChanged(item, newQuantity, holder.getAdapterPosition());
            }
        });

        holder.removeBtn.setOnClickListener(v -> listener.onItemRemoved(item, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemCartName, itemSize, itemColor, itemCartPrice, itemCartQuantity;
        ImageView itemCartPlus, itemCartMinus;
        ImageButton removeBtn;

        public CartViewHolder(View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemCartName = itemView.findViewById(R.id.item_cart_name);
            itemSize = itemView.findViewById(R.id.itemSize);
            itemColor = itemView.findViewById(R.id.itemColor);
            itemCartPrice = itemView.findViewById(R.id.item_cart_price);
            itemCartQuantity = itemView.findViewById(R.id.item_cart_quantity);
            itemCartPlus = itemView.findViewById(R.id.item_cart_plus);
            itemCartMinus = itemView.findViewById(R.id.item_cart_minus);
            removeBtn = itemView.findViewById(R.id.removeBtn);
        }
    }
}

package com.example.prm392_onlineshoemanagement.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Activity.CheckoutActivity;
import com.example.prm392_onlineshoemanagement.Adapter.CartItemAdapter;
import com.example.prm392_onlineshoemanagement.Model.*;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.DecimalFormat;
import java.util.*;

public class CartFragment extends Fragment {
    private RecyclerView cartRecyclerView;
    private CartItemAdapter cartAdapter;
    private List<CartModel> cartItems = new ArrayList<>();
    private Map<Integer, ProductModel> productMap = new HashMap<>();
    private Map<Integer, SizeModel> sizeMap = new HashMap<>();
    private Map<Integer, ColorModel> colorMap = new HashMap<>();
    private Map<Integer, ProductSizeColorModel> pscMap = new HashMap<>();

    private TextView totalAmountTxt, emptyCartMessage;
    private Button checkoutBtn;
    private double totalAmount = 0.0;
    private DatabaseReference cartRef;
    private boolean isLocalCartUpdate = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);
        cartRecyclerView = view.findViewById(R.id.cartRecyclerView);
        totalAmountTxt = view.findViewById(R.id.totalAmountTxt);
        checkoutBtn = view.findViewById(R.id.checkoutBtn);
        emptyCartMessage = view.findViewById(R.id.emptyCartMessage);

        cartAdapter = new CartItemAdapter(cartItems, new CartItemAdapter.OnCartItemInteractionListener() {
            @Override
            public void onQuantityChanged(CartModel item, int quantity, int position) {
                isLocalCartUpdate = true;
                item.setQuantity(quantity);
                updateCartItemInFirebase(item);
                cartAdapter.notifyItemChanged(position);
                updateCartTotal();
            }

            @Override
            public void onItemRemoved(CartModel item, int position) {
                // Hiển thị dialog xác nhận trước khi xóa
                new AlertDialog.Builder(getContext())
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn có muốn xóa sản phẩm khỏi giỏ hàng không?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            isLocalCartUpdate = true;
                            cartItems.remove(item);
                            removeCartItemFromFirebase(item);
                            cartAdapter.notifyItemRemoved(position);
                            updateCartTotal();
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                        .show();
            }
        });

        cartRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartRecyclerView.setAdapter(cartAdapter);

        loadCartData();

        checkoutBtn.setOnClickListener(v -> proceedToCheckout());

        return view;
    }

    private void loadCartData() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        cartRef = FirebaseDatabase.getInstance().getReference("Cart").child(userId);

        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isLocalCartUpdate) {
                    isLocalCartUpdate = false;
                    return;
                }
                cartItems.clear();
                productMap.clear();
                sizeMap.clear();
                colorMap.clear();
                pscMap.clear();

                for (DataSnapshot cartSnap : snapshot.getChildren()) {
                    CartModel cart = cartSnap.getValue(CartModel.class);
                    if (cart == null) continue;

                    cartItems.add(cart);

                    int pscId = cart.getProductSizeColorId();
                    DatabaseReference pscRef = FirebaseDatabase.getInstance().getReference("ProductSizeColor").child(String.valueOf(pscId));

                    pscRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshotPSC) {
                            ProductSizeColorModel psc = snapshotPSC.getValue(ProductSizeColorModel.class);
                            if (psc != null) {
                                pscMap.put(pscId, psc);

                                loadProduct(psc.getProductId());
                                loadSize(psc.getSizeId());
                                loadColor(psc.getColorId());
                            }
                        }
                        @Override public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
                // Cập nhật dữ liệu cho adapter với các map mới nhất
                cartAdapter.setData(cartItems, pscMap, productMap, sizeMap, colorMap);
                cartAdapter.notifyDataSetChanged();
                updateCartTotal();

                boolean isEmpty = cartItems.isEmpty();
                totalAmountTxt.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
                checkoutBtn.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
                emptyCartMessage.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error loading cart: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProduct(int productId) {
        if (productMap.containsKey(productId)) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Product").child(String.valueOf(productId));
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ProductModel product = snapshot.getValue(ProductModel.class);
                if (product != null) productMap.put(productId, product);
                // Cập nhật lại adapter và tổng tiền
                cartAdapter.setData(cartItems, pscMap, productMap, sizeMap, colorMap);
                cartAdapter.notifyDataSetChanged();
                updateCartTotal();
            }
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadSize(int sizeId) {
        if (sizeMap.containsKey(sizeId)) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Size").child(String.valueOf(sizeId));
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                SizeModel size = snapshot.getValue(SizeModel.class);
                if (size != null) sizeMap.put(sizeId, size);
                // Cập nhật lại adapter và tổng tiền
                cartAdapter.setData(cartItems, pscMap, productMap, sizeMap, colorMap);
                cartAdapter.notifyDataSetChanged();
                updateCartTotal();
            }
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadColor(int colorId) {
        if (colorMap.containsKey(colorId)) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Colors").child(String.valueOf(colorId));
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ColorModel color = snapshot.getValue(ColorModel.class);
                if (color != null) colorMap.put(colorId, color);
                // Cập nhật lại adapter và tổng tiền
                cartAdapter.setData(cartItems, pscMap, productMap, sizeMap, colorMap);
                cartAdapter.notifyDataSetChanged();
                updateCartTotal();
            }
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateCartTotal() {
        totalAmount = 0;
        for (CartModel item : cartItems) {
            ProductSizeColorModel psc = pscMap.get(item.getProductSizeColorId());
            if (psc != null) {
                ProductModel product = productMap.get(psc.getProductId());
                if (product != null) {
                    totalAmount += item.getQuantity() * product.getPrice();
                }
            }
        }
        totalAmountTxt.setText("Tổng cộng: " + new DecimalFormat("#,###").format(totalAmount) + "đ");
    }

    private void updateCartItemInFirebase(CartModel item) {
        cartRef.child(String.valueOf(item.getProductSizeColorId())).setValue(item);
    }

    private void removeCartItemFromFirebase(CartModel item) {
        cartRef.child(String.valueOf(item.getProductSizeColorId())).removeValue();
    }

    private void proceedToCheckout() {
        Intent intent = new Intent(getContext(), CheckoutActivity.class);
        intent.putExtra("totalAmount", totalAmount);
        startActivity(intent);
    }
}

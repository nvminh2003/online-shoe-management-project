package com.example.prm392_onlineshoemanagement.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.example.prm392_onlineshoemanagement.R;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.WishlistAdapter;
import com.example.prm392_onlineshoemanagement.Model.WishlistModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;

public class WishListFragment extends Fragment {
    private RecyclerView recyclerView;
    private WishlistAdapter adapter;
    private List<WishlistModel> wishlistItems;
    private TextView noWishlistText;


    public WishListFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        // Initialize the RecyclerView and set the layout manager to GridLayoutManager with 2 columns
        recyclerView = view.findViewById(R.id.ViewWishlist);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // Initialize the wishlistItems list
        wishlistItems = new ArrayList<>();

        // Initialize the TextView and Button for the empty wishlist message and go-home button
        noWishlistText = view.findViewById(R.id.noWishlistText);

        // Load wishlist data from Firebase
        loadWishlistData();

        return view;
    }

    private void loadWishlistData() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            String userId = auth.getCurrentUser().getUid();
            DatabaseReference wishlistRef = FirebaseDatabase.getInstance().getReference("Wishlist").child(userId);

            wishlistRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    // Lấy danh sách productId từ wishlist
                    List<ProductModel> productList = new ArrayList<>();
                    List<WishlistModel> wishlistModels = new ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        WishlistModel item = snapshot.getValue(WishlistModel.class);
                        if (item != null) {
                            wishlistModels.add(item);
                        }
                    }
                    if (wishlistModels.isEmpty()) {
                        noWishlistText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                        return;
                    }
                    // Lấy thông tin sản phẩm cho từng productId
                    for (WishlistModel item : wishlistModels) {
                        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("Product").child(String.valueOf(item.getProductId()));
                        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot productSnap) {
                                ProductModel product = productSnap.getValue(ProductModel.class);
                                if (product != null) {
                                    productList.add(product);
                                }
                                // Khi đã lấy đủ sản phẩm, cập nhật adapter
                                if (productList.size() == wishlistModels.size()) {
                                    adapter = new com.example.prm392_onlineshoemanagement.Adapter.WishlistAdapter(productList, getActivity());
                                    recyclerView.setAdapter(adapter);
                                    noWishlistText.setVisibility(View.GONE);
                                    recyclerView.setVisibility(View.VISIBLE);
                                }
                            }
                            @Override
                            public void onCancelled(DatabaseError error) {}
                        });
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Toast.makeText(getContext(), "Error loading wishlist: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

}

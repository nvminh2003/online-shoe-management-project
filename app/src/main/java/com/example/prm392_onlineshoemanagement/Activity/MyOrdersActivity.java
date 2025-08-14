package com.example.prm392_onlineshoemanagement.Activity;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.OrdersAdapter;
import com.example.prm392_onlineshoemanagement.Model.OrderModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private RecyclerView ordersRecyclerView;
    private OrdersAdapter ordersAdapter;
    private List<OrderModel> orderList;
    private FirebaseAuth auth;
    private DatabaseReference database;
    private ImageButton backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_order);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViewsAndData();
        listionOnClick();
        loadUserOrders();
    }

    private void listionOnClick() {
        backBtn.setOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void initializeViewsAndData() {
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        backBtn = findViewById(R.id.backBtn);
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference("Orders");
        orderList = new ArrayList<>();
        ordersAdapter = new OrdersAdapter(orderList);
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ordersRecyclerView.setAdapter(ordersAdapter);
    }

    private void loadUserOrders() {
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference userOrdersRef = database;

        userOrdersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                orderList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    OrderModel order = dataSnapshot.getValue(OrderModel.class);
                    if (order != null && userId.equals(order.getUserId())) {
                        orderList.add(order);
                    }
                }
                ordersAdapter.notifyDataSetChanged();
                if (orderList.isEmpty()) {
                    Toast.makeText(MyOrdersActivity.this, "No orders found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MyOrdersActivity.this, "Error loading orders: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
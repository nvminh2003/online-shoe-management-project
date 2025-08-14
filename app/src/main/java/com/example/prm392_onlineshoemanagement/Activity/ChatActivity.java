package com.example.prm392_onlineshoemanagement.Activity;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Adapter.ChatAdapter;
import com.example.prm392_onlineshoemanagement.Model.ChatMessageModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatActivity extends AppCompatActivity {
    private RecyclerView recyclerViewChat;
    private EditText etMessage;
    private ImageView btnSend;
    private ChatAdapter chatAdapter;
    private List<ChatMessageModel> messageList;
    private Set<String> messageKeys;
    private String currentUserId;
    private String chatUserId;
    private String senderId;
    private String receiverId;
    private DatabaseReference myRef;
    private static final String ADMIN_ID = "UeXtAyAdiOea9s3yZ7b1SGNWfa62";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Ẩn ActionBar để tránh hiển thị tiêu đề mặc định
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize views
        initializeViews();

        // Initialize Firebase and user
        initializeFirebaseAndUser();
        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> {
            finish();
        });

        // Initialize chat room
        initializeChatRoom();
    }

    private void initializeViews() {
        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        // Setup RecyclerView
        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));

        // Initialize message list and keys
        messageList = new ArrayList<>();
        messageKeys = new HashSet<>();

        // Initialize Adapter
        chatAdapter = new ChatAdapter(this, messageList);
        recyclerViewChat.setAdapter(chatAdapter);
    }

    private void initializeFirebaseAndUser() {
        // Firebase Database Reference
        myRef = FirebaseDatabase.getInstance().getReference("Messages");

        // Get current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        } else {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeChatRoom() {
        // Retrieve chat room ID from intent
        chatUserId = getIntent().getStringExtra("chat_room_id");

        // If no chat room ID is provided, generate a new one
        if (chatUserId == null || chatUserId.isEmpty()) {
            chatUserId = myRef.push().getKey();
        }

        // Determine sender and receiver based on current user
        if (currentUserId.equals(ADMIN_ID)) {
            // Admin is sending a message
            senderId = ADMIN_ID;
            receiverId = chatUserId;
        } else {
            // Regular user is sending a message
            senderId = currentUserId;
            receiverId = ADMIN_ID;
        }

        // Hide chat if user ID matches admin ID
        if (chatUserId.equals(ADMIN_ID)) {
            Toast.makeText(this, "Cannot create chat with admin ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup send message listener
        btnSend.setOnClickListener(v -> sendMessage());

        // Load and listen for messages
        checkOrCreateChatRoom();
        loadMessages();
        listenForNewMessages();
    }

    private void loadMessages() {
        myRef.orderByChild("timestamp").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                messageList.clear();
                messageKeys.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    ChatMessageModel message = snapshot.getValue(ChatMessageModel.class);
                    if (message != null) {
                        // Check if the message is related to the current user
                        boolean isMessageRelatedToUser =
                                message.getUserId().equals(currentUserId) ||
                                        message.getAdminId().equals(currentUserId);

                        if (isMessageRelatedToUser) {
                            String key = snapshot.getKey();
                            if (key != null && !messageKeys.contains(key)) {
                                messageList.add(message);
                                messageKeys.add(key);
                            }
                        }
                    }
                }

                // Sort messages by timestamp
                Collections.sort(messageList, (m1, m2) ->
                        Long.compare(m1.getTimestamp(), m2.getTimestamp()));

                updateMessageList();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ChatActivity.this,
                        "Failed to load messages: " + databaseError.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void listenForNewMessages() {
        myRef.orderByChild("timestamp").addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                ChatMessageModel message = dataSnapshot.getValue(ChatMessageModel.class);
                if (message != null) {
                    // Check if the message is related to the current user
                    boolean isMessageRelatedToUser =
                            message.getUserId().equals(currentUserId) ||
                                    message.getAdminId().equals(currentUserId);

                    if (isMessageRelatedToUser) {
                        String key = dataSnapshot.getKey();
                        if (key != null && !messageKeys.contains(key)) {
                            messageList.add(message);
                            messageKeys.add(key);

                            // Sort messages to maintain order
                            Collections.sort(messageList, (m1, m2) ->
                                    Long.compare(m1.getTimestamp(), m2.getTimestamp()));

                            chatAdapter.notifyDataSetChanged();
                            recyclerViewChat.scrollToPosition(messageList.size() - 1);
                        }
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {}

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this,
                        "Firebase error: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateMessageList() {
        chatAdapter.notifyDataSetChanged();
        if (!messageList.isEmpty()) {
            recyclerViewChat.scrollToPosition(messageList.size() - 1);
        }
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (!messageText.isEmpty() && isNetworkAvailable()) {
            long timestamp = System.currentTimeMillis();
            ChatMessageModel newMessage = new ChatMessageModel(senderId, receiverId, messageText, timestamp);
            String messageKey = myRef.push().getKey();

            if (messageKey != null) {
                myRef.child(messageKey).setValue(newMessage)
                        .addOnSuccessListener(aVoid -> {
                            etMessage.setText("");
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(ChatActivity.this,
                                    "Failed to send: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        });
            }
        } else if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void checkOrCreateChatRoom() {
        myRef.orderByChild("userId").equalTo(currentUserId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists() && !currentUserId.equals(ADMIN_ID)) {
                            createWelcomeMessage();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ChatActivity.this,
                                "Error checking chat room: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createWelcomeMessage() {
        String welcomeMessage = "Xin chào! Hãy đặt câu hỏi cho Admin.";
        long timestamp = System.currentTimeMillis();
        ChatMessageModel firstMessage = new ChatMessageModel(currentUserId, ADMIN_ID, welcomeMessage, timestamp);
        String messageKey = myRef.push().getKey();

        if (messageKey != null) {
            myRef.child(messageKey).setValue(firstMessage)
                    .addOnFailureListener(e -> {
                        Toast.makeText(ChatActivity.this,
                                "Failed to create welcome message: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }
}
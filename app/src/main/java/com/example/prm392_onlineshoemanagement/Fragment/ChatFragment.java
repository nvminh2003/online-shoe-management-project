package com.example.prm392_onlineshoemanagement.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.prm392_onlineshoemanagement.Activity.ChatActivity;
import com.example.prm392_onlineshoemanagement.Adapter.ChatRoomAdapter;
import com.example.prm392_onlineshoemanagement.Model.ChatMessageModel;
import com.example.prm392_onlineshoemanagement.Model.ChatRoom;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatFragment extends Fragment {
    private ListView chatListView;
    private ChatRoomAdapter adapter;
    private List<ChatRoom> chatRooms = new ArrayList<>();
    private DatabaseReference databaseReference;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.chat_list, container, false);
        chatListView = view.findViewById(R.id.chat_list_view);

        adapter = new ChatRoomAdapter(getActivity(), chatRooms);
        chatListView.setAdapter(adapter);

        // Lấy dữ liệu từ Firebase
        fetchChatRooms();

        // Xử lý sự kiện click vào phòng chat
        chatListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getActivity(), ChatActivity.class);
                intent.putExtra("chat_room_id", chatRooms.get(position).getUserId()); // Truyền userId của User vào ChatActivity
                startActivity(intent);
            }
        });

        return view;
    }

    private void fetchChatRooms() {
        databaseReference = FirebaseDatabase.getInstance().getReference("Messages");

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getActivity(), "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        String currentUserId = currentUser.getUid();

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Set<String> userIds = new HashSet<>();
                chatRooms.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    ChatMessageModel message = data.getValue(ChatMessageModel.class);
                    if (message != null && message.getUserId() != null && message.getAdminId() != null) {
                        if (message.getUserId().equals(currentUserId) || message.getAdminId().equals(currentUserId)) {
                            userIds.add(message.getUserId());
                        }
                    }
                }

                String ADMIN_ID = "UeXtAyAdiOea9s3yZ7b1SGNWfa62";
                for (String userId : userIds) {
                    // Nếu là admin đăng nhập và userId cũng là admin thì bỏ qua
                    if (currentUserId.equals(ADMIN_ID) && userId.equals(ADMIN_ID)) {
                        continue;
                    }
                    chatRooms.add(new ChatRoom(userId, "Chat với Admin"));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Lỗi tải dữ liệu chat: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}

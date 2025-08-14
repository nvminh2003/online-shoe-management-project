package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.prm392_onlineshoemanagement.Model.ChatRoom;
import com.example.prm392_onlineshoemanagement.R;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;

import java.util.List;
import com.bumptech.glide.Glide;

public class ChatRoomAdapter extends ArrayAdapter<ChatRoom> {
    public ChatRoomAdapter(Context context, List<ChatRoom> chatRooms) {
        super(context, 0, chatRooms);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ChatRoom chatRoom = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.chat_item, parent, false);
        }

        ImageView avatar = convertView.findViewById(R.id.avatar);
        TextView name = convertView.findViewById(R.id.chat_room_name);
        TextView time = convertView.findViewById(R.id.last_message_time);

        // Lấy userId từ chatRoom
        String userId = chatRoom.getUserId();

        // Lấy tên/email và avatar từ Firebase
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String email = snapshot.child("email").getValue(String.class);
                    String displayName = snapshot.child("name").getValue(String.class);
                    String avatarUrl = snapshot.child("avatar").getValue(String.class);
                    if (displayName != null && !displayName.isEmpty()) {
                        name.setText(displayName);
                    } else if (email != null) {
                        name.setText(email);
                    } else {
                        name.setText("Unknown");
                    }
                    // Set avatar nếu có, nếu không thì dùng mặc định
                    if (avatarUrl != null && !avatarUrl.isEmpty()) {
                        Glide.with(getContext())
                                .load(avatarUrl)
                                .placeholder(R.drawable.ic_avartar)
                                .error(R.drawable.ic_avartar)
                                .circleCrop()
                                .into(avatar);
                    } else {
                        avatar.setImageResource(R.drawable.ic_avartar);
                    }
                } else {
                    name.setText("Unknown");
                    avatar.setImageResource(R.drawable.ic_avartar);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                name.setText("Unknown");
                avatar.setImageResource(R.drawable.ic_avartar);
            }
        });

        // Lấy tin nhắn cuối cùng của userId này
        DatabaseReference messagesRef = FirebaseDatabase.getInstance().getReference("Messages");
        messagesRef.orderByChild("userId").equalTo(userId)
            .limitToLast(1)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    long lastTimestamp = 0;
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Long ts = data.child("timestamp").getValue(Long.class);
                        if (ts != null) lastTimestamp = ts;
                    }
                    if (lastTimestamp > 0) {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm dd/MM/yyyy");
                        String formatted = sdf.format(new java.util.Date(lastTimestamp));
                        time.setText(formatted);
                    } else {
                        time.setText("");
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    time.setText("");
                }
            });

        return convertView;
    }
}
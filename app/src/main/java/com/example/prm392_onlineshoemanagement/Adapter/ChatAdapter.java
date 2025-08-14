package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.ChatMessageModel;
import com.example.prm392_onlineshoemanagement.R;
import com.google.firebase.auth.FirebaseAuth;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.widget.ImageView;


import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {
    private Context context;
    List<ChatMessageModel> messageList;
    private String currentUserId;
    public ChatAdapter(Context context, List<ChatMessageModel> messageList) {
        this.context = context;
        this.messageList = messageList;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "";
    }


    @NonNull
    @Override
    public ChatAdapter.ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == 0) {
            view = LayoutInflater.from(context).inflate(R.layout.item_chat_user, parent, false);
        } else {
            view = LayoutInflater.from(context).inflate(R.layout.item_chat_bot, parent, false);
        }
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatAdapter.ChatViewHolder holder, int position) {
        ChatMessageModel message = messageList.get(position);
        holder.txtMessage.setText(message.getMessage());

        ImageView avatar = holder.itemView.findViewById(R.id.avatar);
        if (getItemViewType(position) == 0) {
            // Tin nhắn của user hiện tại: ẩn avatar
            avatar.setVisibility(View.GONE);
        } else {
            // Tin nhắn của người nhận: hiển thị avatar
            avatar.setVisibility(View.VISIBLE);
            // Admin: luôn dùng avatar mặc định
            avatar.setImageResource(R.drawable.ic_avartar);
            // Nếu muốn lấy avatar người nhận từ Firebase, thêm code ở đây
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }
    @Override
    public int getItemViewType(int position) {
        ChatMessageModel message = messageList.get(position);
        if (message.getUserId() != null && currentUserId != null) {
            return message.getUserId().equals(currentUserId) ? 0 : 1;
        }
        return 1; // Mặc định là tin nhắn của admin nếu có lỗi
    }
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.tvMessage);
        }
    }
}

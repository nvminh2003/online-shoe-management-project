package com.example.prm392_onlineshoemanagement.Adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.bumptech.glide.Glide;
import com.example.prm392_onlineshoemanagement.Model.NotificationModel;
import com.example.prm392_onlineshoemanagement.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;



public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
    private List<NotificationModel> notificationList;
    private static final String TAG = "NotificationAdapter";

    public NotificationAdapter(List<NotificationModel> notificationList) {
        this.notificationList = notificationList != null ? notificationList : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationModel notification = notificationList.get(position);

        if (notification == null) {
            Log.e(TAG, "Lỗi: notification null tại vị trí " + position);
            return;
        }

        Log.d(TAG, "Hiển thị thông báo: " + notification.toString());

        holder.title.setText(notification.getTitle());
        holder.message.setText(notification.getMessage());

        String formattedDate = formatTimestamp(notification.getTimestamp());
        holder.timestamp.setText(formattedDate);

        if (notification.getImageUrl() != null && !notification.getImageUrl().isEmpty()) {
            Glide.with(holder.imageView.getContext())
                    .load(notification.getImageUrl())  // Use Glide to load image
                    .into(holder.imageView);
        }
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public void updateData(List<NotificationModel> newList) {
        if (newList == null) {
            Log.e(TAG, "Danh sách thông báo mới null!");
            return;
        }

        notificationList.clear();
        notificationList.addAll(newList);
        Log.d(TAG, "Cập nhật danh sách: " + notificationList.size() + " items");
        notifyDataSetChanged();
    }

    // Helper method to format timestamp into human-readable date
    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date date = new Date(timestamp);
        return sdf.format(date);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, timestamp;
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtNotificationTitle);
            message = itemView.findViewById(R.id.txtNotificationMessage);
            timestamp = itemView.findViewById(R.id.txtNotificationTimestamp); // Timestamp TextView
            imageView = itemView.findViewById(R.id.imgNotification); // ImageView for loading image
        }
    }
}


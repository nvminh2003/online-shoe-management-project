package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.R;

import java.util.ArrayList;

public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.ViewHolder> {
    private ArrayList<ColorModel> colors;
    private int selectedColorPosition = -1;
    private final OnColorClickListener listener;
    private Context context;

    public interface OnColorClickListener {
        void onColorSelected(ColorModel color);
    }

    public ColorAdapter(ArrayList<ColorModel> colors, OnColorClickListener listener) {
        this.colors = colors;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_color, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ColorModel color = colors.get(position);
        holder.colorText.setText(color.getValue());

        if (selectedColorPosition == position) {
            holder.colorText.setBackgroundResource(R.drawable.blue_bg);
            holder.colorText.setTextColor(context.getResources().getColor(R.color.white));
        } else {
            holder.colorText.setBackgroundResource(R.drawable.stoke_bg);
            holder.colorText.setTextColor(context.getResources().getColor(R.color.black));
        }

        holder.itemView.setOnClickListener(view -> {
            selectedColorPosition = position;
            listener.onColorSelected(color);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return colors != null ? colors.size() : 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView colorText;
        public ViewHolder(View itemView) {
            super(itemView);
            colorText = itemView.findViewById(R.id.colorText);
        }
    }

    public void resetSelection() {
        selectedColorPosition = -1;
        notifyDataSetChanged();
    }
} 
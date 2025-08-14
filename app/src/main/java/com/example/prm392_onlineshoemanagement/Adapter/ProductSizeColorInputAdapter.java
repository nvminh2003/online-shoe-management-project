 package com.example.prm392_onlineshoemanagement.Adapter;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Model.ColorModel;
import com.example.prm392_onlineshoemanagement.Model.ProductSizeColorModel;
import com.example.prm392_onlineshoemanagement.Model.SizeModel;
import com.example.prm392_onlineshoemanagement.R;

import java.util.ArrayList;
import java.util.List;

public class ProductSizeColorInputAdapter extends RecyclerView.Adapter<ProductSizeColorInputAdapter.ViewHolder> {
    private List<ProductSizeColorModel> pscList;
    private List<SizeModel> sizeList;
    private List<ColorModel> colorList;
    private Context context;
    private OnRemoveClickListener removeClickListener;

    public interface OnRemoveClickListener {
        void onRemove(int position);
    }

    public ProductSizeColorInputAdapter(List<ProductSizeColorModel> pscList, List<SizeModel> sizeList, List<ColorModel> colorList, OnRemoveClickListener removeClickListener) {
        this.pscList = pscList;
        this.sizeList = sizeList;
        this.colorList = colorList;
        this.removeClickListener = removeClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.viewholder_psc_input, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductSizeColorModel psc = pscList.get(position);
        // Size spinner
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, getSizeTitles());
        holder.spSize.setAdapter(sizeAdapter);
        int sizePos = getSizePositionById(psc.getSizeId());
        if (sizePos >= 0) holder.spSize.setSelection(sizePos, false);
        holder.spSize.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            int lastValidPos = sizePos;
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                int selectedId = sizeList.get(pos).getId();
                // Kiểm tra trùng lặp với dòng khác
                boolean isDuplicate = false;
                for (int i = 0; i < pscList.size(); i++) {
                    if (i != position && pscList.get(i).getSizeId() == selectedId && pscList.get(i).getColorId() == psc.getColorId()) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (isDuplicate) {
                    Toast.makeText(context, "Đã tồn tại dòng với size và màu này!", Toast.LENGTH_SHORT).show();
                    holder.spSize.setSelection(lastValidPos, false);
                } else {
                    psc.setSizeId(selectedId);
                    lastValidPos = pos;
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        // Color spinner
        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, getColorTitles());
        holder.spColor.setAdapter(colorAdapter);
        int colorPos = getColorPositionById(psc.getColorId());
        if (colorPos >= 0) holder.spColor.setSelection(colorPos, false);
        holder.spColor.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            int lastValidPos = colorPos;
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                int selectedId = colorList.get(pos).getId();
                // Kiểm tra trùng lặp với dòng khác
                boolean isDuplicate = false;
                for (int i = 0; i < pscList.size(); i++) {
                    if (i != position && pscList.get(i).getSizeId() == psc.getSizeId() && pscList.get(i).getColorId() == selectedId) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (isDuplicate) {
                    Toast.makeText(context, "Đã tồn tại dòng với size và màu này!", Toast.LENGTH_SHORT).show();
                    holder.spColor.setSelection(lastValidPos, false);
                } else {
                    psc.setColorId(selectedId);
                    lastValidPos = pos;
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        // Quantity
        holder.etQuantity.setText(psc.getQuantity() > 0 ? String.valueOf(psc.getQuantity()) : "");
        holder.etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                try {
                    int q = Integer.parseInt(s.toString());
                    psc.setQuantity(q);
                } catch (Exception e) {
                    psc.setQuantity(0);
                }
            }
        });
        // Remove
        holder.btnRemove.setOnClickListener(v -> {
            if (removeClickListener != null) removeClickListener.onRemove(position);
        });
    }

    @Override
    public int getItemCount() {
        return pscList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        Spinner spSize, spColor;
        EditText etQuantity;
        ImageButton btnRemove;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            spSize = itemView.findViewById(R.id.spSize);
            spColor = itemView.findViewById(R.id.spColor);
            etQuantity = itemView.findViewById(R.id.etQuantity);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }

    private List<String> getSizeTitles() {
        List<String> titles = new ArrayList<>();
        for (SizeModel s : sizeList) titles.add(String.valueOf(s.getValue()));
        return titles;
    }
    private int getSizePositionById(int id) {
        for (int i = 0; i < sizeList.size(); i++) if (sizeList.get(i).getId() == id) return i;
        return 0;
    }
    private List<String> getColorTitles() {
        List<String> titles = new ArrayList<>();
        for (ColorModel c : colorList) titles.add(c.getValue());
        return titles;
    }
    private int getColorPositionById(int id) {
        for (int i = 0; i < colorList.size(); i++) if (colorList.get(i).getId() == id) return i;
        return 0;
    }
}

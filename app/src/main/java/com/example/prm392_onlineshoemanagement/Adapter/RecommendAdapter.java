package com.example.prm392_onlineshoemanagement.Adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm392_onlineshoemanagement.Fragment.ProductDetailFragment;
import com.example.prm392_onlineshoemanagement.R;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterInside;
import com.bumptech.glide.request.RequestOptions;
import com.example.prm392_onlineshoemanagement.Model.ProductModel;
import com.example.prm392_onlineshoemanagement.databinding.ViewholderRecommendBinding;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class RecommendAdapter extends RecyclerView.Adapter<RecommendAdapter.ViewHolder> {
    private final ArrayList<ProductModel> products;
    private final FragmentActivity activity;

    public RecommendAdapter(ArrayList<ProductModel> products, FragmentActivity activity) {
        this.products = products;
        this.activity = activity;
    }

    @NonNull
    @Override
    public RecommendAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderRecommendBinding binding = ViewholderRecommendBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecommendAdapter.ViewHolder holder, int position) {
        ProductModel product = products.get(position);

        holder.binding.titleTxt.setText(product.getTitle());
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(product.getPrice()) + "đ";
        holder.binding.priceTxt.setText(formattedPrice);
        holder.binding.ratetxt.setText(String.format("%.1f", product.getRating()));

        Glide.with(activity) // Sử dụng activity thay vì context
                .load(product.getPicUrl().get(0))
                .apply(new RequestOptions().transform(new CenterInside()))
                .into(holder.binding.pict);

        // Chuyển sang ProductDetailFragment khi click
        holder.itemView.setOnClickListener(v -> {
            ProductDetailFragment fragment = ProductDetailFragment.newInstance(product.getId());
            activity.getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment) // Cập nhật ID container phù hợp
                    .addToBackStack("ProductDetailFragment")
                    .commit();
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ViewholderRecommendBinding binding;

        public ViewHolder(ViewholderRecommendBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

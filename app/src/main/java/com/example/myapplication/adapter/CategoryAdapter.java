package com.example.myapplication.adapter;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private final List<Category> list;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0; // ✅ mặc định chọn mục đầu tiên ("Tất cả")

    public CategoryAdapter(List<Category> list, OnCategoryClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = list.get(position);
        holder.tvName.setText(category.getName());

        boolean isSelected = (position == selectedPosition && category.getId() != -100);
        holder.tvName.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
        holder.tvName.setTextColor(ContextCompat.getColor(
                holder.itemView.getContext(),
                isSelected ? R.color.teal_200 : android.R.color.black
        ));

        holder.itemView.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            int prevPos = selectedPosition;
            selectedPosition = adapterPos;

            if (prevPos != RecyclerView.NO_POSITION) {
                notifyItemChanged(prevPos);
            }
            notifyItemChanged(selectedPosition);

            listener.onCategoryClick(list.get(selectedPosition));
        });
    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
        }
    }
}

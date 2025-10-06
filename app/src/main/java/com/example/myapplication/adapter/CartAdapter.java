package com.example.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.CartItem;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnItemChangeListener {
        void onQuantityChanged(CartItem item, int newQty);
        void onDelete(CartItem item);
        void onItemSelectedChanged(CartItem item, boolean isSelected);
    }

    // 🔹 Thêm interface cho click vào item
    public interface OnItemClickListener {
        void onItemClick(CartItem item);
    }

    private final Context context;
    private final List<CartItem> cartList;
    private final OnItemChangeListener listener;
    private final OnItemClickListener clickListener;

    // ✅ Constructor 4 tham số
    public CartAdapter(Context context, List<CartItem> cartList,
                       OnItemChangeListener listener,
                       OnItemClickListener clickListener) {
        this.context = context;
        this.cartList = cartList;
        this.listener = listener;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);

        holder.tvTitle.setText(item.getTitle());

        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        holder.tvPrice.setText(df.format(item.getPrice()) + " đ");
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
        holder.checkBox.setChecked(item.isSelected());

        // ========================
        // Load ảnh (File → URL → Drawable → Default)
        // ========================
        if (item.getImage() != null && !item.getImage().isEmpty()) {
            File imgFile = new File(item.getImage());
            if (imgFile.exists()) {
                Picasso.get().load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);
            } else if (item.getImage().startsWith("http")) {
                Picasso.get().load(item.getImage())
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);
            } else {
                int resId = context.getResources()
                        .getIdentifier(item.getImage(), "drawable", context.getPackageName());
                holder.imgBook.setImageResource(resId != 0 ? resId : R.mipmap.ic_launcher);
            }
        } else {
            holder.imgBook.setImageResource(R.mipmap.ic_launcher);
        }

        // ✅ CLICK vào item
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(item);
            }
        });

        // Checkbox thay đổi
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setSelected(isChecked);
            listener.onItemSelectedChanged(item, isChecked);
        });

        // Nút tăng
        holder.btnIncrease.setOnClickListener(v -> {
            int newQty = item.getQuantity() + 1;
            item.setQuantity(newQty);
            holder.tvQuantity.setText(String.valueOf(newQty));
            listener.onQuantityChanged(item, newQty);
        });

        // Nút giảm
        holder.btnDecrease.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                int newQty = item.getQuantity() - 1;
                item.setQuantity(newQty);
                holder.tvQuantity.setText(String.valueOf(newQty));
                listener.onQuantityChanged(item, newQty);
            }
        });

        // Nút xóa
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageView imgBook;
        TextView tvTitle, tvPrice, tvQuantity;
        ImageView btnIncrease, btnDecrease;
        ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkboxCart);
            imgBook = itemView.findViewById(R.id.imgBookCart);
            tvTitle = itemView.findViewById(R.id.tvTitleCart);
            tvPrice = itemView.findViewById(R.id.tvPriceCart);
            tvQuantity = itemView.findViewById(R.id.tvQuantityCart);
            btnIncrease = itemView.findViewById(R.id.btnIncreaseCart);
            btnDecrease = itemView.findViewById(R.id.btnDecreaseCart);
            btnDelete = itemView.findViewById(R.id.btnDeleteCart);
        }
    }
}

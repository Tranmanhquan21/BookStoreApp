package com.example.myapplication.adapter;
import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.OrderItem;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {

    private final Context context;
    private final List<OrderItem> orderItems;

    public OrderItemAdapter(Context context, List<OrderItem> orderItems) {
        this.context = context;
        this.orderItems = orderItems;
    }

    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_item, parent, false);
        return new OrderItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        OrderItem item = orderItems.get(position);

        // Hiển thị tên sách
        holder.tvBookTitle.setText(item.getTitle());

        // Định dạng tiền tệ (VNĐ)
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        String priceText = formatter.format(item.getPrice()) + " đ x " + item.getQuantity();
        String totalText = formatter.format(item.getTotal()) + " đ";

        holder.tvBookPriceQuantity.setText(priceText);
        holder.tvItemTotal.setText(totalText);

        // ==== Load hình ảnh ====
        if (item.getImage() != null && !item.getImage().isEmpty()) {
            File imgFile = new File(item.getImage());
            if (imgFile.exists()) {
                // Load ảnh từ file cục bộ
                Picasso.get()
                        .load(imgFile)
                        .placeholder(R.drawable.game)
                        .error(R.drawable.game)
                        .into(holder.ivBookImage);
            } else if (item.getImage().startsWith("http") || item.getImage().startsWith("content://")) {
                // Load ảnh từ URL hoặc content provider
                Picasso.get()
                        .load(Uri.parse(item.getImage()))
                        .placeholder(R.drawable.game)
                        .error(R.drawable.game)
                        .into(holder.ivBookImage);
            } else {
                // Load ảnh từ drawable resource (theo tên)
                int resId = holder.itemView.getContext()
                        .getResources()
                        .getIdentifier(item.getImage(), "drawable",
                                holder.itemView.getContext().getPackageName());
                if (resId != 0) {
                    holder.ivBookImage.setImageResource(resId);
                } else {
                    holder.ivBookImage.setImageResource(R.drawable.game);
                }
            }
        } else {
            holder.ivBookImage.setImageResource(R.drawable.game);
        }
    }

    @Override
    public int getItemCount() {
        return orderItems.size();
    }

    static class OrderItemViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBookImage;
        TextView tvBookTitle, tvBookPriceQuantity, tvItemTotal;

        public OrderItemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBookImage = itemView.findViewById(R.id.ivBookImage);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookPriceQuantity = itemView.findViewById(R.id.tvBookPriceQuantity);
            tvItemTotal = itemView.findViewById(R.id.tvItemTotal);
        }
    }
}


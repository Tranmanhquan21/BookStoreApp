package com.example.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.CartItem;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;

public class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.CheckoutViewHolder> {

    private final Context context;
    private final List<CartItem> checkoutList;

    public CheckoutAdapter(Context context, List<CartItem> checkoutList) {
        this.context = context;
        this.checkoutList = checkoutList;
    }

    @NonNull
    @Override
    public CheckoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_checkout, parent, false);
        return new CheckoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckoutViewHolder holder, int position) {
        CartItem item = checkoutList.get(position);

        holder.tvTitle.setText(item.getTitle());

        // Format giá tiền: 100000 -> 100.000
        java.text.DecimalFormat decimalFormat = new java.text.DecimalFormat("#,###");
        String formattedPrice = decimalFormat.format(item.getPrice());
        holder.tvPrice.setText("Giá: " + formattedPrice + " đ");

        holder.tvQuantity.setText("Số lượng: " + item.getQuantity());

        // ✅ Load ảnh (File → URL → Drawable → Default)
        loadImage(holder.imgBook, item.getImage());
    }

    @Override
    public int getItemCount() {
        return checkoutList.size();
    }

    public static class CheckoutViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView tvTitle, tvPrice, tvQuantity;

        public CheckoutViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgCheckout);
            tvTitle = itemView.findViewById(R.id.tvCheckoutTitleItem);
            tvPrice = itemView.findViewById(R.id.tvCheckoutPriceItem);
            tvQuantity = itemView.findViewById(R.id.tvCheckoutQtyItem);
        }
    }

    // ========================
    // 🔹 Hàm load ảnh chung
    // ========================
    private void loadImage(ImageView imageView, String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);

            if (imgFile.exists()) {
                // ✅ File local
                Picasso.get()
                        .load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(imageView);

            } else if (imagePath.startsWith("http") || imagePath.startsWith("https")) {
                // ✅ URL online
                Picasso.get()
                        .load(imagePath)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(imageView);

            } else {
                // ✅ Drawable resource name (ví dụ: "book_icon")
                int resId = context.getResources().getIdentifier(
                        imagePath, "drawable", context.getPackageName());
                if (resId != 0) {
                    imageView.setImageResource(resId);
                } else {
                    // ❌ Không hợp lệ → fallback mặc định
                    imageView.setImageResource(R.mipmap.ic_launcher);
                }
            }
        } else {
            // ✅ Không có ảnh
            imageView.setImageResource(R.mipmap.ic_launcher);
        }
    }
}

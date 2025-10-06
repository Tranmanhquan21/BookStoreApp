package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Book;
import com.example.myapplication.ui.BookDetailActivity;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;

public class FlashSaleAdapter extends RecyclerView.Adapter<FlashSaleAdapter.ViewHolder> {

    private final Context context;
    private final List<Book> books;

    public FlashSaleAdapter(Context context, List<Book> books) {
        this.context = context;
        this.books = books;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_flash_sale, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = books.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvPrice.setText(book.getPrice() + " đ");
        holder.tvOldPrice.setText(book.getPrice() * 3 + " đ"); // giá cũ = giá gốc x3
        // Gạch ngang giá cũ
        holder.tvOldPrice.setPaintFlags(holder.tvOldPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);

        // Load ảnh
        if (book.getImage() != null && !book.getImage().isEmpty()) {
            File imgFile = new File(book.getImage());
            if (imgFile.exists()) {
                Picasso.get().load(imgFile).placeholder(R.mipmap.ic_launcher).into(holder.imgBook);
            } else if (book.getImage().startsWith("http")) {
                Picasso.get().load(book.getImage()).placeholder(R.mipmap.ic_launcher).into(holder.imgBook);
            } else {
                int resId = context.getResources().getIdentifier(book.getImage(), "drawable", context.getPackageName());
                if (resId != 0) holder.imgBook.setImageResource(resId);
                else holder.imgBook.setImageResource(R.mipmap.ic_launcher);
            }
        }

        // Click mở BookDetailActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookDetailActivity.class);
            intent.putExtra("bookId", book.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView tvTitle, tvPrice, tvOldPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgBookFlashSale);
            tvTitle = itemView.findViewById(R.id.tvBookTitleFlashSale);
            tvPrice = itemView.findViewById(R.id.tvBookPriceFlashSale);
            tvOldPrice = itemView.findViewById(R.id.tvBookOldPriceFlashSale);
        }
    }
}

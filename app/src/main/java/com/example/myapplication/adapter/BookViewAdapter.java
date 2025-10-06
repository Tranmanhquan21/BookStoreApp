package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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
import java.text.DecimalFormat;
import java.util.List;

public class BookViewAdapter extends RecyclerView.Adapter<BookViewAdapter.BookViewHolder> {

    private final Context context;
    private final List<Book> bookList;

    public BookViewAdapter(Context context, List<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book_view, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());

        // Format giá tiền (có dấu chấm ngăn cách hàng nghìn)
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        String formattedPrice = decimalFormat.format(book.getPrice());
        holder.tvPrice.setText(formattedPrice + " đ");

        // ============================
        // Load ảnh (File → URL → Drawable → Default)
        // ============================
        String imagePath = book.getImage();

        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);

            if (imgFile.exists()) {
                // 📂 Ảnh trong bộ nhớ
                Picasso.get()
                        .load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);

            } else if (imagePath.startsWith("http")) {
                // 🌐 Ảnh online
                Picasso.get()
                        .load(imagePath)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);

            } else {
                // 🎨 Ảnh drawable (ví dụ "book1")
                int resId = context.getResources().getIdentifier(
                        imagePath, "drawable", context.getPackageName());

                if (resId != 0) {
                    holder.imgBook.setImageResource(resId);
                } else {
                    holder.imgBook.setImageResource(R.mipmap.ic_launcher);
                }
            }
        } else {
            holder.imgBook.setImageResource(R.mipmap.ic_launcher);
        }

        // Click item → mở BookDetailActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookDetailActivity.class);
            intent.putExtra("bookId", book.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView tvTitle, tvPrice;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgBook);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}

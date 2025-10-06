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
import com.example.myapplication.model.Book;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;

public class SuggestedBookAdapter extends RecyclerView.Adapter<SuggestedBookAdapter.SuggestedBookViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Book book);
    }

    private final Context context;
    private final List<Book> bookList;
    private final OnItemClickListener listener;

    public SuggestedBookAdapter(Context context, List<Book> bookList, OnItemClickListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SuggestedBookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_suggested_book, parent, false);
        return new SuggestedBookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuggestedBookViewHolder holder, int position) {
        Book book = bookList.get(position);
        holder.tvTitle.setText(book.getTitle());

        // Format giá tiền có dấu chấm ngăn cách hàng nghìn
        java.text.DecimalFormat decimalFormat = new java.text.DecimalFormat("#,###");
        holder.tvPrice.setText(decimalFormat.format(book.getPrice()) + " đ");

        // ============================
        // Load ảnh (File → URL → Drawable → Default)
        // ============================
        if (book.getImage() != null && !book.getImage().isEmpty()) {
            File imgFile = new File(book.getImage());

            if (imgFile.exists()) {
                // Trường hợp ảnh là file trong bộ nhớ
                Picasso.get().load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);

            } else if (book.getImage().startsWith("http")) {
                // Trường hợp ảnh là URL online
                Picasso.get().load(Uri.parse(book.getImage()))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);

            } else {
                // Trường hợp ảnh là tên resource trong drawable (ví dụ "book1")
                int resId = context.getResources()
                        .getIdentifier(book.getImage(), "drawable", context.getPackageName());
                if (resId != 0) {
                    holder.imgBook.setImageResource(resId);
                } else {
                    holder.imgBook.setImageResource(R.mipmap.ic_launcher);
                }
            }

        } else {
            holder.imgBook.setImageResource(R.mipmap.ic_launcher);
        }

        // Click item → mở chi tiết
        holder.itemView.setOnClickListener(v -> listener.onItemClick(book));
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    static class SuggestedBookViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView tvTitle, tvPrice;

        public SuggestedBookViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgBook);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}

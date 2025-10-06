package com.example.myapplication.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Book;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.text.DecimalFormat;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Book book);   // click vào toàn bộ item
        void onEdit(Book book);        // chỉ dùng cho admin
        void onDelete(Book book);      // chỉ dùng cho admin
    }

    private final Context context;
    private final List<Book> bookList;
    private final OnItemClickListener listener;
    private final boolean isAdmin;  // ✅ phân quyền

    public BookAdapter(Context context, List<Book> bookList, OnItemClickListener listener, boolean isAdmin) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
        this.isAdmin = isAdmin;
    }

    public void updateList(List<Book> newList) {
        bookList.clear();
        bookList.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ⚡ Nếu là admin thì hiển thị layout có nút edit/delete, ngược lại hiển thị layout thường
        int layout = isAdmin ? R.layout.item_book : R.layout.item_book_home;
        View view = LayoutInflater.from(context).inflate(layout, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());

        // Nếu có TextView tác giả và số lượng thì set luôn
        if (holder.tvAuthor != null) {
            holder.tvAuthor.setText("Tác giả: " + book.getAuthor());
        }
        if (holder.tvQuantity != null) {
            holder.tvQuantity.setText("Số lượng: " + book.getQuantity());
        }

        // Định dạng giá tiền
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        String formattedPrice = decimalFormat.format(book.getPrice());
        holder.tvPrice.setText("Giá: " + formattedPrice + " đ");

        // ========================
        // Load ảnh (File → URL → Drawable → Default)
        // ========================
        if (book.getImage() != null && !book.getImage().isEmpty()) {
            File imgFile = new File(book.getImage());
            if (imgFile.exists()) {
                // Trường hợp image là đường dẫn file trong máy
                Picasso.get()
                        .load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);
            } else if (book.getImage().startsWith("http")) {
                // Trường hợp image là URL
                Picasso.get()
                        .load(Uri.parse(book.getImage()))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.imgBook);
            } else {
                // Trường hợp image là tên resource trong drawable
                int resId = context.getResources().getIdentifier(
                        book.getImage(), "drawable", context.getPackageName());
                if (resId != 0) {
                    holder.imgBook.setImageResource(resId);
                } else {
                    holder.imgBook.setImageResource(R.mipmap.ic_launcher);
                }
            }
        } else {
            holder.imgBook.setImageResource(R.mipmap.ic_launcher);
        }

        // Click toàn bộ item để xem chi tiết
        holder.itemView.setOnClickListener(v -> listener.onItemClick(book));

        // Nếu là admin thì xử lý nút edit/delete
        if (isAdmin) {
            if (holder.btnEdit != null) {
                holder.btnEdit.setOnClickListener(v -> listener.onEdit(book));
            }
            if (holder.btnDelete != null) {
                holder.btnDelete.setOnClickListener(v -> listener.onDelete(book));
            }
        }
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView tvTitle, tvPrice, tvAuthor, tvQuantity;
        ImageButton btnEdit, btnDelete;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgBook);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            // Chỉ có trong layout admin
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

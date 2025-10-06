package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.BookAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.model.Book;

import java.util.Collections;
import java.util.List;

public class SachMoiActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private BookDAO bookDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sach_moi);

        recyclerView = findViewById(R.id.recyclerViewSachMoi);
        // 👉 Grid 2 cột
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        ImageButton btnBack = findViewById(R.id.btnBackSachMoi);
        btnBack.setOnClickListener(v -> onBackPressed());

        bookDAO = new BookDAO(this);
        List<Book> books = bookDAO.getAllBooks();

        // 🔹 Sắp xếp id giảm dần (mới nhất lên đầu)
        Collections.sort(books, (b1, b2) -> Integer.compare(b2.getId(), b1.getId()));

        // 🔹 Dùng BookAdapter với user thường (isAdmin = false → item_book_home)
        adapter = new BookAdapter(this, books, new BookAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Book book) {
                // 👉 Mở BookDetailActivity khi click
                Intent intent = new Intent(SachMoiActivity.this, BookDetailActivity.class);
                intent.putExtra("bookId", book.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Book book) {
                // Không dùng ở đây
            }

            @Override
            public void onDelete(Book book) {
                // Không dùng ở đây
            }
        }, false);

        recyclerView.setAdapter(adapter);
    }
}

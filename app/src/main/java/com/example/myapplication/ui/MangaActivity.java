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
import com.example.myapplication.dao.CategoryDAO;
import com.example.myapplication.model.Book;
import com.example.myapplication.model.Category;

import java.util.ArrayList;
import java.util.List;

public class MangaActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private BookDAO bookDAO;
    private CategoryDAO categoryDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manga);

        recyclerView = findViewById(R.id.recyclerViewManga);
        // 👉 Hiển thị 2 cột
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        bookDAO = new BookDAO(this);
        categoryDAO = new CategoryDAO(this);

        // Nút quay lại
        ImageButton btnBack = findViewById(R.id.btnBackManga);
        btnBack.setOnClickListener(v -> onBackPressed());

        // 🔹 Lấy danh mục Manga
        Category mangaCategory = categoryDAO.getCategoryByName("Manga");
        List<Book> mangaBooks = new ArrayList<>();

        if (mangaCategory != null) {
            mangaBooks = bookDAO.getBooksByCategory(mangaCategory.getId());
        }

        // 🔹 Dùng BookAdapter với user thường (isAdmin = false → dùng item_book_home)
        adapter = new BookAdapter(this, mangaBooks, new BookAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Book book) {
                // 👉 Mở BookDetailActivity khi click vào sách
                Intent intent = new Intent(MangaActivity.this, BookDetailActivity.class);
                intent.putExtra("bookId", book.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Book book) {
                // Manga không cần
            }

            @Override
            public void onDelete(Book book) {
                // Manga không cần
            }
        }, false);

        recyclerView.setAdapter(adapter);
    }
}

package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.BookAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.model.Book;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    RecyclerView rvBooks;
    BookDAO bookDAO;
    List<Book> bookList;
    BookAdapter adapter;
    Button btnAddBook, btnStatistic, btnFilter, btnTotalRevenue, btnReport;
    EditText etSearch, etFilterAuthor, etFilterPrice;
    ImageButton btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Ánh xạ view
        rvBooks = findViewById(R.id.rvBooks);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));


        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddBook = findViewById(R.id.btnAddBook);
        btnFilter = findViewById(R.id.btnFilter);
        etFilterAuthor = findViewById(R.id.etFilterAuthor);
        etFilterPrice = findViewById(R.id.etFilterPrice);

        ImageView btnBack = findViewById(R.id.btnBack);

        // DAO
        bookDAO = new BookDAO(this);
        bookList = bookDAO.getAllBooks();

        // Nút back
        btnBack.setOnClickListener(v -> finish());



        // Adapter (admin = true)
        adapter = new BookAdapter(this, bookList, new BookAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Book book) {
                Intent intent = new Intent(DashboardActivity.this, BookDetailActivity.class);
                intent.putExtra("bookId", book.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Book book) {
                Intent intent = new Intent(DashboardActivity.this, EditBookActivity.class);
                intent.putExtra("editBook", book);
                startActivity(intent);
            }

            @Override
            public void onDelete(Book book) {
                new androidx.appcompat.app.AlertDialog.Builder(DashboardActivity.this)
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn có chắc muốn xóa \"" + book.getTitle() + "\"?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            if (bookDAO.deleteBook(book.getId())) {
                                Toast.makeText(DashboardActivity.this,
                                        "Đã xóa: " + book.getTitle(),
                                        Toast.LENGTH_SHORT).show();
                                bookList.remove(book);
                                adapter.notifyDataSetChanged();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        }, true); // ✅ true = admin

        rvBooks.setAdapter(adapter);

        // Nút thêm sách
        btnAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddBookActivity.class);
            startActivity(intent);
        });

        // Nút tìm kiếm
        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            filterBooks(keyword, "", -1);
        });

        // Nút lọc
        btnFilter.setOnClickListener(v -> {
            String author = etFilterAuthor.getText().toString().trim();
            String priceStr = etFilterPrice.getText().toString().trim();
            double maxPrice = -1;
            if (!priceStr.isEmpty()) {
                try {
                    maxPrice = Double.parseDouble(priceStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Giá phải là số", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            filterBooks("", author, maxPrice);
        });
    }

    // Lọc sách
    private void filterBooks(String title, String author, double maxPrice) {
        List<Book> allBooks = bookDAO.getAllBooks();
        List<Book> filtered = new ArrayList<>();

        for (Book book : allBooks) {
            boolean match = true;

            if (!title.isEmpty() && !book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                match = false;
            }
            if (!author.isEmpty() && !book.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                match = false;
            }
            if (maxPrice > 0 && book.getPrice() > maxPrice) {
                match = false;
            }

            if (match) filtered.add(book);
        }

        bookList.clear();
        bookList.addAll(filtered);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bookList.clear();
        bookList.addAll(bookDAO.getAllBooks());
        adapter.notifyDataSetChanged();
    }
}

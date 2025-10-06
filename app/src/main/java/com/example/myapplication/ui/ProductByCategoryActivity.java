package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.BookAdapter;
import com.example.myapplication.adapter.CategoryAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.dao.CategoryDAO;
import com.example.myapplication.model.Book;
import com.example.myapplication.model.Category;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class ProductByCategoryActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private RecyclerView rvBooks, rvCategories;
    private EditText etSearch;
    private TabLayout tabLayout;

    private BookDAO bookDAO;
    private CategoryDAO categoryDAO;

    private BookAdapter bookAdapter;
    private CategoryAdapter categoryAdapter;
    private List<Book> bookList;
    private List<Category> categoryList;

    private int categoryId;  // -1 = tất cả
    private int userRole;    // 0 = user, 1 = admin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_by_category);

        initView();
        setupDrawer();
        setupCategories();
        setupTabs();
        setupSearch();
        setupBooksRecycler();

        // Nhận intent
        categoryId = getIntent().getIntExtra("categoryId", -1);
        userRole = getIntent().getIntExtra("role", 0);

        loadBooks();
    }

    // === Ánh xạ view ===
    private void initView() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        rvBooks = findViewById(R.id.recyclerViewBooks);
        rvCategories = findViewById(R.id.recyclerViewCategories);
        etSearch = findViewById(R.id.etSearch);
        tabLayout = findViewById(R.id.tabLayoutCategories);

        bookDAO = new BookDAO(this);
        categoryDAO = new CategoryDAO(this);

        rvBooks.setLayoutManager(new GridLayoutManager(this, 2));
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
    }

    // === Drawer toggle ===
    private void setupDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    // === Setup danh mục trong Drawer ===
    private void setupCategories() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category(-1, "Tất cả"));
        categoryList.addAll(categoryDAO.getAllCategories());
        categoryList.add(new Category(-100, "Quay lại"));

        categoryAdapter = new CategoryAdapter(categoryList, category -> {
            if (category.getId() == -100) {
                finish();
            } else {
                categoryId = category.getId();
                loadBooks();
                drawerLayout.closeDrawers();
                syncTabWithCategory(categoryId);
            }
        });
        rvCategories.setAdapter(categoryAdapter);
    }

    // === Setup TabLayout danh mục ===
    private void setupTabs() {
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("Tất cả").setTag(-1));

        List<Category> allCategories = categoryDAO.getAllCategories();
        for (Category cat : allCategories) {
            tabLayout.addTab(tabLayout.newTab().setText(cat.getName()).setTag(cat.getId()));
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                categoryId = (int) tab.getTag();
                loadBooks();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // === Setup ô tìm kiếm ===
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String keyword = s.toString().trim();
                if (keyword.isEmpty()) {
                    loadBooks();
                } else {
                    searchBooks(keyword);
                }
            }
        });
    }

    // === Setup RecyclerView sách ===
    private void setupBooksRecycler() {
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(this, bookList, new BookAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Book book) {
                Intent intent = new Intent(ProductByCategoryActivity.this, BookDetailActivity.class);
                intent.putExtra("bookId", book.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Book book) {
                Intent intent = new Intent(ProductByCategoryActivity.this, EditBookActivity.class);
                intent.putExtra("book", book);
                startActivity(intent);
            }

            @Override
            public void onDelete(Book book) {
                confirmDelete(book);
            }
        }, userRole == 1);

        rvBooks.setAdapter(bookAdapter);
    }

    // === Load sách theo category ===
    private void loadBooks() {
        bookList.clear();
        if (categoryId == -1) {
            bookList.addAll(bookDAO.getAllBooks());
        } else {
            bookList.addAll(bookDAO.getBooksByCategory(categoryId));
        }
        if (bookAdapter != null) bookAdapter.notifyDataSetChanged();
    }

    // === Tìm sách theo keyword ===
    private void searchBooks(String keyword) {
        bookList.clear();
        List<Book> result = bookDAO.searchBooks(keyword);

        if (categoryId != -1) {
            for (Book b : result) {
                if (b.getCategoryId() == categoryId) {
                    bookList.add(b);
                }
            }
        } else {
            bookList.addAll(result);
        }
        if (bookAdapter != null) bookAdapter.notifyDataSetChanged();
    }

    // === Xóa sách ===
    private void confirmDelete(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sách")
                .setMessage("Bạn có chắc muốn xóa \"" + book.getTitle() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (bookDAO.deleteBook(book.getId())) {
                        bookList.remove(book);
                        bookAdapter.notifyDataSetChanged();
                        Toast.makeText(this, "Đã xóa sách", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // === Đồng bộ TabLayout với Drawer ===
    private void syncTabWithCategory(int categoryId) {
        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);
            if (tab != null && tab.getTag() instanceof Integer) {
                int tabCategoryId = (int) tab.getTag();
                if (tabCategoryId == categoryId) {
                    tab.select();
                    break;
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }
}

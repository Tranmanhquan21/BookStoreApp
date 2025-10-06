package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.CategoryAdapter;
import com.example.myapplication.dao.CategoryDAO;
import com.example.myapplication.model.Category;

import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    CategoryAdapter adapter;
    CategoryDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        recyclerView = findViewById(R.id.recyclerViewCategory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dao = new CategoryDAO(this);
        List<Category> list = dao.getAllCategories();

        adapter = new CategoryAdapter(list, category -> {
            // Khi click vào Category -> mở ProductByCategoryActivity
            Intent i = new Intent(CategoryActivity.this, ProductByCategoryActivity.class);
            i.putExtra("categoryId", category.getId());
            startActivity(i);
        });
        recyclerView.setAdapter(adapter);
    }
}

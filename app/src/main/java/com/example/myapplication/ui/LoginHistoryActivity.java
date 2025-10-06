package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.LoginHistoryAdapter;
import com.example.myapplication.dao.LoginHistoryDAO;
import com.example.myapplication.model.LoginHistory;

import java.util.List;

public class LoginHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private LoginHistoryAdapter adapter;
    private LoginHistoryDAO dao;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_history);
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        recyclerView = findViewById(R.id.recyclerViewLoginHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userId = getIntent().getIntExtra("user_id", -1);

        dao = new LoginHistoryDAO(this);
        List<LoginHistory> list = dao.getLoginHistoryByUser(userId);

        adapter = new LoginHistoryAdapter(this, list);
        recyclerView.setAdapter(adapter);
    }
}

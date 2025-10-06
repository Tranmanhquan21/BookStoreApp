package com.example.myapplication.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;

public class SettingsActivity extends AppCompatActivity {

    private ImageView backIcon;
    private TextView tvLogout, tvAccountSecurity;
    private int userId;   // ✅ thêm biến userId

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_settings);

        // ✅ Lấy userId từ SharedPreferences
        SharedPreferences sp = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        userId = sp.getInt("user_id", -1);

        initViews();
        setupListeners();
    }

    private void initViews() {
        backIcon = findViewById(R.id.back_icon);
        tvLogout = findViewById(R.id.tvLogout);
        tvAccountSecurity = findViewById(R.id.tvAccountSecurity);
    }

    private void setupListeners() {
        // Quay lại màn hình trước
        backIcon.setOnClickListener(v -> finish());

        // Tài khoản & Bảo mật
        tvAccountSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, UserDetailActivity.class);
            intent.putExtra("user_id", userId); // ✅ truyền đúng userId
            startActivity(intent);
        });

        // Đăng xuất
        tvLogout.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            // Xóa stack để không quay lại
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}

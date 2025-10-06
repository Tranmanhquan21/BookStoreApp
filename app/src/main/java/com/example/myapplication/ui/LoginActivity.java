package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.dao.LoginHistoryDAO;
import com.example.myapplication.dao.UserDAO;
import com.example.myapplication.model.LoginHistory;
import com.example.myapplication.model.User;
import com.example.myapplication.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.TextView;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText edtUsername, edtPassword;
    private MaterialButton buttonLogin;
    private TextView textRegister,textForgotPassword;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        textForgotPassword = findViewById(R.id.textForgotPassword);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        buttonLogin = findViewById(R.id.button6);
        textRegister = findViewById(R.id.textRegister);

        userDAO = new UserDAO(this);
        buttonLogin.setOnClickListener(v -> loginUser());

        textRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
        textForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });
    }

    private void loginUser() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = userDAO.getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            Toast.makeText(this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();

            // ✅ Lưu lịch sử đăng nhập
            LoginHistoryDAO historyDAO = new LoginHistoryDAO(this);
            String timeNow = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date());
            LoginHistory history = new LoginHistory(0, user.getId(), timeNow);
            historyDAO.insertHistory(history);

            // ✅ Lưu user_id và quyền admin vào SharedPreferences
            getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    .edit()
                    .putInt("user_id", user.getId())
                    .putBoolean("isAdmin", user.isAdmin())   // thêm dòng này
                    .apply();

            // Chuyển sang MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);

            // Kết thúc LoginActivity để không quay lại khi nhấn nút back
            finish();
        } else {
            Toast.makeText(this, "Sai tên đăng nhập hoặc mật khẩu", Toast.LENGTH_SHORT).show();
        }
    }

}

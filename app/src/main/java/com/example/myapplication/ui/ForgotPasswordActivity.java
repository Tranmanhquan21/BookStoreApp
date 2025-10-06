package com.example.myapplication.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.dao.UserDAO;
import com.example.myapplication.model.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Random;

public class ForgotPasswordActivity extends AppCompatActivity {

    TextInputEditText edtEmail;
    MaterialButton btnSend;
    ImageView backIcon;
    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        edtEmail = findViewById(R.id.edtEmail);
        btnSend = findViewById(R.id.btnSend);
        backIcon = findViewById(R.id.back_icon);
        backIcon.setOnClickListener(v -> finish());
        userDAO = new UserDAO(this);

        btnSend.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();

            if (email.isEmpty()) {
                edtEmail.setError("Please enter your email");
                return;
            }

            // Lấy user theo email
            User user = userDAO.getUserByEmail(email);
            if (user == null) {
                Toast.makeText(this, "Email không tồn tại", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo password mới random
            String newPassword = generateRandomPassword();
            user.setPassword(newPassword);

            // Update DB
            int updated = userDAO.updateUser(user);
            if (updated > 0) {
                new AlertDialog.Builder(this)
                        .setTitle("Reset thành công")
                        .setMessage("Mật khẩu mới của bạn là:\n\n" + newPassword)
                        .setPositiveButton("Copy", (dialog, which) -> {
                            copyToClipboard(newPassword);
                            Toast.makeText(this, "Đã copy mật khẩu vào clipboard", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            } else {
                Toast.makeText(this, "Lỗi khi cập nhật mật khẩu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%!";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 10; i++) { // tăng lên 10 ký tự cho mạnh hơn
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("New Password", text);
        clipboard.setPrimaryClip(clip);
    }
}
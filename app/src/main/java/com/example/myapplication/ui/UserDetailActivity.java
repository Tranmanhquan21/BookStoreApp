package com.example.myapplication.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.dao.UserDAO;
import com.example.myapplication.model.User;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class UserDetailActivity extends AppCompatActivity {

    private ImageView imgAvatar;
    private EditText etEmail, etUsername, etPassword, etRole, etAddress, et_id;
    private Button btnSave;
    private UserDAO userDAO;
    private User currentUser;
    private Uri selectedAvatarUri;

    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    try {
                        String savedPath = copyAvatarToInternalStorage(uri);
                        selectedAvatarUri = Uri.fromFile(new File(savedPath));
                        imgAvatar.setImageURI(selectedAvatarUri);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Lỗi lưu avatar", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        // Ánh xạ view
        imgAvatar = findViewById(R.id.img_avatar);
        etEmail = findViewById(R.id.et_email);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etRole = findViewById(R.id.et_role);

        et_id = findViewById(R.id.et_id);
        btnSave = findViewById(R.id.btn_save);

        userDAO = new UserDAO(this);

        ImageView backIcon = findViewById(R.id.back_icon);

        backIcon.setOnClickListener(v -> {
            getOnBackPressedDispatcher().onBackPressed();
        });


        int userId = getIntent().getIntExtra("user_id", -1);
        if (userId != -1) {
            currentUser = userDAO.getUserById(userId);
            if (currentUser != null) {
                bindUser(currentUser);
            }
        }

        // Chọn avatar
        imgAvatar.setOnClickListener(v -> chooseAvatar());

        // Lưu thông tin
        btnSave.setOnClickListener(v -> saveUser(currentUser));
    }

    private void chooseAvatar() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    private void bindUser(User user) {
        etEmail.setText(user.getEmail());
        etUsername.setText(user.getUsername());
        etPassword.setText(user.getPassword()); // hiển thị rõ password
        etRole.setText(String.valueOf(user.getRole()));
        et_id.setText(String.valueOf(user.getId()));
        String avatarPath = user.getAvatar();
        if (avatarPath != null && !avatarPath.isEmpty()) {
            File imgFile = new File(avatarPath);
            if (imgFile.exists()) {
                imgAvatar.setImageURI(Uri.fromFile(imgFile));
                selectedAvatarUri = Uri.fromFile(imgFile);
            } else {
                imgAvatar.setImageResource(R.drawable.ic_user);
            }
        } else {
            imgAvatar.setImageResource(R.drawable.ic_user);
        }
    }

    private void saveUser(User user) {
        String email = etEmail.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Kiểm tra không được để trống
        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email, username và password không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra email hợp lệ
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra password theo pattern
        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        if (!password.matches(passwordPattern)) {
            Toast.makeText(this, "Password phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt", Toast.LENGTH_LONG).show();
            return;
        }


        // Nếu hợp lệ thì cập nhật user
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(password);

        if (selectedAvatarUri != null) {
            user.setAvatar(selectedAvatarUri.getPath());
        }

        int updated = userDAO.updateUser(user);
        if (updated > 0) {
            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
        }
    }


    private String copyAvatarToInternalStorage(Uri uri) throws IOException {
        InputStream input = getContentResolver().openInputStream(uri);
        File file = new File(getFilesDir(), "avatar_" + System.currentTimeMillis() + ".jpg");
        OutputStream output = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        input.close();
        output.close();
        return file.getAbsolutePath();
    }
}

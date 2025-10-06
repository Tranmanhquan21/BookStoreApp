package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class UserDAO {
    private DatabaseHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Đăng ký người dùng mới
    public boolean register(User user) {
        if (getUserByUsername(user.getUsername()) != null) return false; // đã có username
        if (getUserByEmail(user.getEmail()) != null) return false;       // đã có email

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());
        values.put("email", user.getEmail());
        values.put("role", user.getRole());
        values.put("avatar", user.getAvatar());

        // Thêm ngày tạo (yyyy-MM-dd)
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        values.put("created_at", today);

        long result = db.insert("User", null, values);
        return result != -1;
    }

    // Lấy user theo username
    public User getUserByUsername(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE username=?", new String[]{username});
        if (cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        cursor.close();
        return null;
    }

    // Lấy user theo id
    public User getUserById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE id=?", new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        cursor.close();
        return null;
    }

    // Lấy user theo email
    public User getUserByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE email=?", new String[]{email});
        if (cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        cursor.close();
        return null;
    }

    // Cập nhật user
    public int updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());
        values.put("email", user.getEmail());
        values.put("role", user.getRole());
        values.put("avatar", user.getAvatar());
        return db.update("User", values, "id=?", new String[]{String.valueOf(user.getId())});
    }

    // Đăng nhập
    public User login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM User WHERE username=? AND password=?",
                new String[]{username, password});
        if (cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        cursor.close();
        return null;
    }

    // 📊 Thống kê số người đăng ký theo tháng (năm hiện tại)
    public Map<Integer, Integer> getRegistrationsByMonth() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Map<Integer, Integer> result = new HashMap<>();

        String sql = "SELECT strftime('%m', created_at) AS month, COUNT(*) AS count " +
                "FROM User " +
                "WHERE strftime('%Y', created_at) = strftime('%Y', 'now') " +
                "GROUP BY month";

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                int month = Integer.parseInt(cursor.getString(cursor.getColumnIndexOrThrow("month")));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
                result.put(month, count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    // 📊 Thống kê đăng ký theo tháng của một năm bất kỳ
    public Map<Integer, Integer> getRegistrationsByMonth(int year) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Map<Integer, Integer> result = new HashMap<>();

        String sql = "SELECT strftime('%m', created_at) AS month, COUNT(*) AS count " +
                "FROM User " +
                "WHERE strftime('%Y', created_at) = ? " +
                "GROUP BY month";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(year)});
        if (cursor.moveToFirst()) {
            do {
                int month = Integer.parseInt(cursor.getString(cursor.getColumnIndexOrThrow("month")));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
                result.put(month, count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    // 📊 Thống kê đăng ký theo khoảng ngày
    public int getRegistrationsByDate(String startDate, String endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM User WHERE date(created_at) BETWEEN date(?) AND date(?)";
        Cursor cursor = db.rawQuery(sql, new String[]{startDate, endDate});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ================== HÀM HỖ TRỢ ==================
    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        user.setRole(cursor.getString(cursor.getColumnIndexOrThrow("role")));
        user.setAvatar(cursor.getString(cursor.getColumnIndexOrThrow("avatar")));
        return user;
    }
}

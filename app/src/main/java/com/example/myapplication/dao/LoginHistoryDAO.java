package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.LoginHistory;

import java.util.ArrayList;
import java.util.List;

public class LoginHistoryDAO {
    private DatabaseHelper dbHelper;

    public LoginHistoryDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Thêm 1 bản ghi lịch sử đăng nhập
    public void insertHistory(LoginHistory history) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("userId", history.getUserId());
        values.put("loginTime", history.getLoginTime());
        db.insert("LoginHistory", null, values);
        db.close();
    }

    // Lấy toàn bộ lịch sử đăng nhập
    public List<LoginHistory> getAllHistory() {
        List<LoginHistory> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM LoginHistory ORDER BY loginTime DESC", null);

        if (cursor.moveToFirst()) {
            do {
                LoginHistory history = new LoginHistory(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("loginTime"))
                );
                list.add(history);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // Lấy lịch sử đăng nhập theo user
    public List<LoginHistory> getLoginHistoryByUser(int userId) {
        List<LoginHistory> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM LoginHistory WHERE userId=? ORDER BY loginTime DESC",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                LoginHistory history = new LoginHistory(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("loginTime"))
                );
                list.add(history);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // Xóa toàn bộ lịch sử (nếu cần)
    public void clearHistory() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("LoginHistory", null, null);
        db.close();
    }
}

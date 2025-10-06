package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    private DatabaseHelper dbHelper;

    public CategoryDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Lấy tất cả danh mục
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Category", null);
        while (c.moveToNext()) {
            Category cat = new Category();
            cat.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            cat.setName(c.getString(c.getColumnIndexOrThrow("name")));
            list.add(cat);
        }
        c.close();
        return list;
    }

    // Thêm danh mục
    public boolean addCategory(String name) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        long result = db.insert("Category", null, values);
        return result != -1;
    }

    // Cập nhật danh mục
    public boolean updateCategory(Category category) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", category.getName());
        int result = db.update("Category", values, "id=?", new String[]{String.valueOf(category.getId())});
        return result > 0;
    }

    // Xóa danh mục
    public boolean deleteCategory(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete("Category", "id=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Lấy 1 danh mục theo id
    public Category getCategoryById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Category WHERE id=?", new String[]{String.valueOf(id)});
        Category category = null;
        if (c.moveToFirst()) {
            category = new Category();
            category.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            category.setName(c.getString(c.getColumnIndexOrThrow("name")));
        }
        c.close();
        return category;
    }
    // Lấy Category theo tên
    public Category getCategoryByName(String name) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Category WHERE name=?", new String[]{name});
        Category category = null;
        if (c.moveToFirst()) {
            category = new Category();
            category.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            category.setName(c.getString(c.getColumnIndexOrThrow("name")));
        }
        c.close();
        return category;
    }

}

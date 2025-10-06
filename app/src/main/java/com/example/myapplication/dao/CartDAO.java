package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    private DatabaseHelper dbHelper;

    public CartDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    private SQLiteDatabase getWritableDb() {
        return dbHelper.getWritableDatabase();
    }

    private SQLiteDatabase getReadableDb() {
        return dbHelper.getReadableDatabase();
    }

    // Thêm sách vào giỏ, nếu đã tồn tại thì tăng số lượng
    public boolean addToCart(CartItem item) {
        SQLiteDatabase db = getWritableDb();

        Cursor cursor = db.query("Cart", null, "bookId=?",
                new String[]{String.valueOf(item.getBookId())}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
            ContentValues cv = new ContentValues();
            cv.put("quantity", currentQty + item.getQuantity());
            int updated = db.update("Cart", cv, "bookId=?", new String[]{String.valueOf(item.getBookId())});
            cursor.close();
            return updated > 0;
        }
        if (cursor != null) cursor.close();

        ContentValues values = new ContentValues();
        values.put("bookId", item.getBookId());
        values.put("title", item.getTitle());
        values.put("price", item.getPrice());
        values.put("image", item.getImage());
        values.put("quantity", item.getQuantity());
        values.put("selected", item.isSelected() ? 1 : 0);

        long id = db.insert("Cart", null, values);
        return id > 0;
    }

    // Xóa sách khỏi giỏ hàng theo id
    public boolean deleteItem(int id) {
        SQLiteDatabase db = getWritableDb();
        int deleted = db.delete("Cart", "id=?", new String[]{String.valueOf(id)});
        return deleted > 0;
    }

    // Cập nhật số lượng
    public boolean updateQuantity(int bookId, int quantity) {
        SQLiteDatabase db = getWritableDb();
        ContentValues cv = new ContentValues();
        cv.put("quantity", quantity);
        int updated = db.update("Cart", cv, "bookId=?", new String[]{String.valueOf(bookId)});
        return updated > 0;
    }

    // Cập nhật trạng thái checkbox
    public boolean updateSelected(int bookId, boolean isSelected) {
        SQLiteDatabase db = getWritableDb();
        ContentValues cv = new ContentValues();
        cv.put("selected", isSelected ? 1 : 0);
        int updated = db.update("Cart", cv, "bookId=?", new String[]{String.valueOf(bookId)});
        return updated > 0;
    }

    // Lấy tất cả item trong giỏ
    public List<CartItem> getAllItems() {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDb();
        Cursor cursor = db.query("Cart", null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(parseCartItem(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // Lấy danh sách item đã chọn để thanh toán
    public List<CartItem> getSelectedItems() {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDb();
        Cursor cursor = db.query("Cart", null, "selected=?", new String[]{"1"}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                CartItem item = parseCartItem(cursor);
                item.setSelected(true);
                list.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // Hàm tiện ích: parse Cursor thành CartItem
    private CartItem parseCartItem(Cursor cursor) {
        CartItem item = new CartItem();
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        item.setBookId(cursor.getInt(cursor.getColumnIndexOrThrow("bookId")));
        item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
        item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
        item.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
        item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
        item.setSelected(cursor.getInt(cursor.getColumnIndexOrThrow("selected")) == 1);
        return item;
    }
}

package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.Order;
import com.example.myapplication.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private DatabaseHelper dbHelper;

    public OrderDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Insert Order và trả về orderId
// Insert Order và trả về orderId
    public long insertOrder(Order order) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("userId", order.getUserId());   // ✅ thêm dòng này để lưu userId
        values.put("totalPrice", order.getTotal());
        values.put("createdAt", order.getDate());
        values.put("status", order.getStatus());
        return db.insert("Orders", null, values);
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Orders ORDER BY datetime(createdAt) DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                order.setDate(cursor.getString(cursor.getColumnIndexOrThrow("createdAt")));
                order.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("totalPrice")));
                order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("userId")));
                orders.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return orders;
    }

    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM Orders WHERE userId=? ORDER BY datetime(createdAt) DESC",
                new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                order.setDate(cursor.getString(cursor.getColumnIndexOrThrow("createdAt")));
                order.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("totalPrice")));
                order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("userId")));
                orders.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return orders;
    }

    // ✅ Tính tổng doanh thu tất cả thời gian
    public double calculateTotalRevenue() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double totalRevenue = 0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT SUM(totalPrice) FROM Orders", null);
            if (cursor.moveToFirst()) {
                totalRevenue = cursor.getDouble(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return totalRevenue;
    }

    // ✅ Tính tổng doanh thu có lọc theo khoảng ngày
    public double calculateTotalRevenue(String startDate, String endDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double totalRevenue = 0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT SUM(totalPrice) FROM Orders " +
                            "WHERE date(createdAt) BETWEEN date(?) AND date(?)",
                    new String[]{startDate, endDate});
            if (cursor.moveToFirst()) {
                totalRevenue = cursor.getDouble(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return totalRevenue;
    }

    public long insertOrderItem(OrderItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("orderId", item.getOrderId());
        values.put("bookId", item.getBookId());
        values.put("title", item.getTitle());
        values.put("price", item.getPrice());
        values.put("quantity", item.getQuantity());
        values.put("image", item.getImage());
        return db.insert("OrderItems", null, values);
    }

    public List<OrderItem> getOrderItems(long orderId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM OrderItems WHERE orderId = ?", new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            do {
                OrderItem item = new OrderItem();
                item.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                item.setOrderId(cursor.getLong(cursor.getColumnIndexOrThrow("orderId")));
                item.setBookId(cursor.getLong(cursor.getColumnIndexOrThrow("bookId")));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                item.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }
    public int getTotalOrdersByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Orders WHERE userId=?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            cursor.close();
            return count;
        }
        cursor.close();
        return 0;
    }

    public double getTotalAmountByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(totalPrice) FROM Orders WHERE userId=?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            double sum = cursor.getDouble(0);
            cursor.close();
            return sum;
        }
        cursor.close();
        return 0;
    }
    public List<OrderItem> getSalesByProduct() {
        List<OrderItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT bookId, title, SUM(quantity) as totalSold, price, image " +
                "FROM OrderItems " +
                "GROUP BY bookId, title, price, image " +
                "ORDER BY totalSold DESC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                OrderItem item = new OrderItem();
                item.setBookId(cursor.getLong(cursor.getColumnIndexOrThrow("bookId")));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("totalSold")));
                item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                item.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // Thống kê số lượng bán theo sản phẩm có lọc ngày
    public List<OrderItem> getSalesByProduct(String startDate, String endDate) {
        List<OrderItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT oi.bookId, oi.title, SUM(oi.quantity) as totalSold, oi.price, oi.image " +
                "FROM OrderItems oi " +
                "JOIN Orders o ON oi.orderId = o.id " +
                "WHERE date(o.createdAt) BETWEEN date(?) AND date(?) " +
                "GROUP BY oi.bookId, oi.title, oi.price, oi.image " +
                "ORDER BY totalSold DESC";

        Cursor cursor = db.rawQuery(query, new String[]{startDate, endDate});
        if (cursor.moveToFirst()) {
            do {
                OrderItem item = new OrderItem();
                item.setBookId(cursor.getLong(cursor.getColumnIndexOrThrow("bookId")));
                item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("totalSold")));
                item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                item.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}

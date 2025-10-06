package com.example.myapplication.dao;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "bookstore.db";
    private static final int DB_VERSION = 31; // tăng version để reset DB

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // =====================
        // Bảng User
        // =====================
        db.execSQL("CREATE TABLE IF NOT EXISTS User (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT, " +
                "email TEXT UNIQUE, " +
                "role TEXT, " +
                "avatar TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Bảng Category
        db.execSQL("CREATE TABLE IF NOT EXISTS Category (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE)");

        // Bảng Book
        db.execSQL("CREATE TABLE IF NOT EXISTS Book (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "price REAL, " +
                "quantity INTEGER, " +
                "image TEXT, " +
                "categoryId INTEGER, " +
                "FOREIGN KEY(categoryId) REFERENCES Category(id))");

        // Bảng Cart
// Bảng Cart
        db.execSQL("CREATE TABLE IF NOT EXISTS Cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bookId INTEGER, " +
                "title TEXT, " +
                "price REAL, " +
                "image TEXT, " +
                "quantity INTEGER, " +
                "selected INTEGER DEFAULT 1, " +
                "FOREIGN KEY(bookId) REFERENCES Book(id))");


        // Bảng Orders
        db.execSQL("CREATE TABLE IF NOT EXISTS Orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "totalPrice REAL, " +
                "createdAt TEXT, " +
                "status TEXT)");

        // Bảng OrderItems
        db.execSQL("CREATE TABLE IF NOT EXISTS OrderItems (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "orderId INTEGER, " +
                "bookId INTEGER, " +
                "title TEXT, " +
                "price REAL, " +
                "quantity INTEGER, " +
                "image TEXT, " +
                "FOREIGN KEY(orderId) REFERENCES Orders(id))");

        // Bảng LoginHistory
        db.execSQL("CREATE TABLE IF NOT EXISTS LoginHistory (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "loginTime TEXT, " +
                "FOREIGN KEY(userId) REFERENCES User(id))");

        // =====================
        // DỮ LIỆU MẪU
        // =====================

        // Admin mặc định
        db.execSQL("INSERT INTO User(username,password,email,role,avatar) " +
                "VALUES('admin','123','admin@book.com','admin','ic_user')");

        // Category mẫu
        db.execSQL("INSERT INTO Category(name) VALUES('Sách giáo khoa')");
        db.execSQL("INSERT INTO Category(name) VALUES('Manga')");
        db.execSQL("INSERT INTO Category(name) VALUES('Tham khảo')");
        db.execSQL("INSERT INTO Category(name) VALUES('Kỹ năng')");
        db.execSQL("INSERT INTO Category(name) VALUES('Tiểu thuyết')");

        // =====================
        // 20 User mẫu (phân bố trong 12 tháng hiện tại, có avatar mặc định)
        // =====================
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);

        for (int i = 1; i <= 20; i++) {
            String username = "user" + i;
            String password = "123456";
            String email = "user" + i + "@gmail.com";
            String role = "user";

            int month = (i % 12) + 1;
            cal.set(currentYear, month - 1, 5 + (i % 20));
            String createdAt = sdf.format(cal.getTime());

            db.execSQL("INSERT INTO User(username,password,email,role,avatar,created_at) " +
                    "VALUES('" + username + "','" + password + "','" + email + "','" + role + "','ic_user','" + createdAt + "')");
        }

        // =====================
        // 50 Book mẫu (chia theo Category, mỗi thể loại 1 ảnh)
        // =====================
        String[][] sampleTitlesByCategory = {
                // 1. Sách giáo khoa
                {"Toán lớp 1", "Ngữ văn lớp 6", "Lịch sử 10", "Địa lý 12", "Hóa học 11"},
                // 2. Manga
                {"One Piece", "Doraemon", "Conan", "Naruto", "Dragon Ball"},
                // 3. Tham khảo
                {"Từ điển Anh - Việt", "Ngữ pháp tiếng Anh", "Bài tập Vật lý nâng cao", "Hướng dẫn ôn thi THPT", "Sổ tay Sinh học"},
                // 4. Kỹ năng
                {"Kỹ năng giao tiếp", "Thuyết trình thành công", "Quản lý thời gian", "Kỹ năng lãnh đạo", "Tư duy phản biện"},
                // 5. Tiểu thuyết
                {"Tiểu thuyết tình yêu", "Tiểu thuyết trinh thám", "Tiểu thuyết phiêu lưu", "Tiểu thuyết lịch sử", "Tiểu thuyết giả tưởng"}
        };

        // Map ảnh theo categoryId
        // book1 = Tham khảo, book2 = Giáo khoa, book3 = Manga, book4 = Kỹ năng, book5 = Tiểu thuyết
        String[] imageByCategory = {"book2", "book3", "book1", "book4", "book5"};

        for (int categoryId = 1; categoryId <= sampleTitlesByCategory.length; categoryId++) {
            String[] titles = sampleTitlesByCategory[categoryId - 1];
            String imageName = imageByCategory[categoryId - 1];

            for (int i = 1; i <= 10; i++) {
                String title = titles[i % titles.length] + " (Tập " + i + ")";
                String author = "Tác giả " + categoryId + "-" + i;
                double price = 20000 + (i * 1000);
                int quantity = (i % 10) + 5;

                db.execSQL("INSERT INTO Book(title,author,price,quantity,image,categoryId) " +
                        "VALUES('" + title + "','" + author + "'," + price + "," + quantity + ",'" + imageName + "'," + categoryId + ")");
            }
        }

        // =====================
// 20 Orders + OrderItems mẫu (trước tháng 4/2025)
// =====================
        for (int i = 1; i <= 20; i++) {
            int userId = (i % 20) + 1;

            // Giới hạn chỉ trong khoảng từ tháng 1 đến tháng 3 năm 2025
            int month = 1 + (i % 3); // chỉ 1, 2, 3
            cal.set(2025, month - 1, 5 + (i % 20), 10, 0, 0); // ví dụ đặt vào buổi sáng 10h
            String createdAt = sdf.format(cal.getTime());
            double totalPrice = 0;

            db.execSQL("INSERT INTO Orders(userId,totalPrice,createdAt,status) " +
                    "VALUES(" + userId + ",0,'" + createdAt + "','completed')");

            Cursor cursor = db.rawQuery("SELECT last_insert_rowid()", null);
            cursor.moveToFirst();
            int orderId = cursor.getInt(0);
            cursor.close();

            int numItems = 1 + (int) (Math.random() * 3);
            for (int j = 0; j < numItems; j++) {
                int bookId = 1 + (int) (Math.random() * 50);
                int quantity = 1 + (int) (Math.random() * 2);

                Cursor c = db.rawQuery("SELECT title, price, image FROM Book WHERE id=?",
                        new String[]{String.valueOf(bookId)});
                if (c.moveToFirst()) {
                    String title = c.getString(0);
                    double price = c.getDouble(1);
                    String image = c.getString(2);

                    totalPrice += price * quantity;

                    db.execSQL("INSERT INTO OrderItems(orderId,bookId,title,price,quantity,image) " +
                            "VALUES(" + orderId + "," + bookId + ",'" + title + "'," + price + "," + quantity + ",'" + image + "')");
                }
                c.close();
            }

            db.execSQL("UPDATE Orders SET totalPrice=" + totalPrice + " WHERE id=" + orderId);
        }

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS OrderItems");
        db.execSQL("DROP TABLE IF EXISTS Orders");
        db.execSQL("DROP TABLE IF EXISTS Cart");
        db.execSQL("DROP TABLE IF EXISTS Book");
        db.execSQL("DROP TABLE IF EXISTS Category");
        db.execSQL("DROP TABLE IF EXISTS LoginHistory");
        db.execSQL("DROP TABLE IF EXISTS User");
        onCreate(db);
    }
}

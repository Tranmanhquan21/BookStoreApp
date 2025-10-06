package com.example.myapplication.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.Book;

import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private DatabaseHelper helper;

    public BookDAO(Context context){
        helper = new DatabaseHelper(context);
    }

    // Thêm sách
    public boolean addBook(Book book){
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", book.getTitle());
        values.put("author", book.getAuthor());
        values.put("price", book.getPrice());
        values.put("quantity", book.getQuantity());
        values.put("image", book.getImage());
        values.put("categoryId", book.getCategoryId());
        long result = db.insert("Book", null, values);
        return result != -1;
    }

    // Tìm sách theo keyword
    public List<Book> searchBooks(String keyword) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Book WHERE title LIKE ? OR author LIKE ?",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"});
        while (c.moveToNext()) {
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    // Cập nhật sách
    public boolean updateBook(Book book){
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", book.getTitle());
        values.put("author", book.getAuthor());
        values.put("price", book.getPrice());
        values.put("quantity", book.getQuantity());
        values.put("image", book.getImage());
        values.put("categoryId", book.getCategoryId());
        int result = db.update("Book", values, "id=?", new String[]{String.valueOf(book.getId())});
        return result > 0;
    }

    // Xóa sách
    public boolean deleteBook(int id){
        SQLiteDatabase db = helper.getWritableDatabase();
        int result = db.delete("Book", "id=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Lấy tất cả sách
    public List<Book> getAllBooks(){
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Book", null);
        while(c.moveToNext()){
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    // Lấy sách theo id
    public Book getBookById(int bookId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Book WHERE id=?", new String[]{String.valueOf(bookId)});
        Book book = null;
        if (c.moveToFirst()) {
            book = cursorToBook(c);
        }
        c.close();
        return book;
    }

    // Lấy sách theo danh mục
    public List<Book> getBooksByCategory(int categoryId) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Book WHERE categoryId=?",
                new String[]{String.valueOf(categoryId)});
        while(c.moveToNext()) {
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    // Lấy sách gợi ý (ngoại trừ 1 sách, random 5 sách)
    public List<Book> getSuggestedBooks(int excludeBookId) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Book WHERE id != ? ORDER BY RANDOM() LIMIT 5",
                new String[]{String.valueOf(excludeBookId)});
        while(c.moveToNext()) {
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    // ================== HÀM HỖ TRỢ ==================
    private Book cursorToBook(Cursor c) {
        Book b = new Book();
        b.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        b.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        b.setAuthor(c.getString(c.getColumnIndexOrThrow("author")));
        b.setPrice(c.getDouble(c.getColumnIndexOrThrow("price")));
        b.setQuantity(c.getInt(c.getColumnIndexOrThrow("quantity")));
        b.setImage(c.getString(c.getColumnIndexOrThrow("image")));
        b.setCategoryId(c.getInt(c.getColumnIndexOrThrow("categoryId")));
        return b;
    }

}

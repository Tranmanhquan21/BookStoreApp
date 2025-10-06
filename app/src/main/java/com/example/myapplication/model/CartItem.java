package com.example.myapplication.model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private int id;         // id trong bảng Cart
    private int bookId;     // id sách
    private String title;
    private double price;
    private String image;
    private int quantity;
    private boolean selected = true; // mặc định đã chọn

    public CartItem() {}

    public CartItem(int bookId, String title, double price, String image, int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
        this.selected = true;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}

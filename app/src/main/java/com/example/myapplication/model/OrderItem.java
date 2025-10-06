package com.example.myapplication.model;

public class OrderItem {
    private long id;
    private long orderId;
    private long bookId;
    private String title;
    private double price;
    private int quantity;
    private String image; // ảnh sản phẩm

    public OrderItem() {}

    // Constructor đầy đủ
    public OrderItem(long orderId, long bookId, String title, double price, int quantity, String image) {
        this.orderId = orderId;
        this.bookId = bookId;
        this.title = title;
        this.price = price;
        this.quantity = quantity;
        this.image = image;
    }

    // Getter & Setter
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }

    public long getBookId() { return bookId; }
    public void setBookId(long bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    // Tính tổng tiền của item
    public double getTotal() {
        return price * quantity;
    }
}

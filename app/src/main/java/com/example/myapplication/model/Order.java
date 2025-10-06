package com.example.myapplication.model;

public class Order {
    private long id;
    private int userId;      // ✅ thêm userId
    private String date;     // ngày đặt hàng dạng String
    private double total;
    private String status;

    public Order() {}

    public Order(int userId, String date, double total, String status) {
        this.userId = userId;
        this.date = date;
        this.total = total;
        this.status = status;
    }

    // Getter & Setter
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

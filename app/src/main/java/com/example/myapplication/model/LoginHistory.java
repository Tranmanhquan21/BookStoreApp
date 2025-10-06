
package com.example.myapplication.model;
public class LoginHistory {
    private int id;
    private int userId;
    private String loginTime;

    public LoginHistory() {}

    public LoginHistory(int id, int userId, String loginTime) {
        this.id = id;
        this.userId = userId;
        this.loginTime = loginTime;
    }

    public LoginHistory(int userId, String loginTime) {
        this.userId = userId;
        this.loginTime = loginTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getLoginTime() { return loginTime; }
    public void setLoginTime(String loginTime) { this.loginTime = loginTime; }
}


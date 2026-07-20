package com.hidrip.model;

import java.sql.Timestamp;

public class PasswordResetToken {
    private int resetId;
    private int userId;
    private String token;
    private Timestamp expiryTime;
    private boolean used;
    private Timestamp createdAt;

    public PasswordResetToken() {
    }

    public PasswordResetToken(int userId, String token, Timestamp expiryTime) {
        this.userId = userId;
        this.token = token;
        this.expiryTime = expiryTime;
    }

    public int getResetId() {
        return resetId;
    }

    public void setResetId(int resetId) {
        this.resetId = resetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Timestamp getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(Timestamp expiryTime) {
        this.expiryTime = expiryTime;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

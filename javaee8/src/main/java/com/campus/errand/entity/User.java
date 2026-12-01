package com.campus.errand.entity;

import java.math.BigDecimal;

public class User {
    private long id;
    private String username;
    private String nickname;
    private String role;
    private BigDecimal balance;
    private BigDecimal frozenBalance;
    private BigDecimal rating;
    private int ratingCount;
    private int status;
    private String passwordHash;

    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isRunner() { return "RUNNER".equals(role); }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public BigDecimal getFrozenBalance() { return frozenBalance; }
    public void setFrozenBalance(BigDecimal frozenBalance) { this.frozenBalance = frozenBalance; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getDisplayName() {
        return nickname == null || nickname.isEmpty() ? username : nickname;
    }
}

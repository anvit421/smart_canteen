package com.canteen.model;

import java.time.LocalDateTime;

/** Abstract parent of Student and Admin (Abstraction + Inheritance + Encapsulation). */
public abstract class User {
    private int userId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String phone;
    private LocalDateTime createdAt;

    // Constructor overloading: one for new users, one for rows loaded from the database
    protected User(String fullName, String email, String passwordHash, String phone) {
        this(0, fullName, email, passwordHash, phone, null);
    }

    protected User(int userId, String fullName, String email, String passwordHash,
                   String phone, LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    /** Each subclass says which role it represents (abstract method -> polymorphism). */
    public abstract String getRole();

    /** Overridden by subclasses. */
    public String getDashboardTitle() { return getRole() + " Dashboard"; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return getRole() + "{id=" + userId + ", name=" + fullName + ", email=" + email + "}";
    }
}

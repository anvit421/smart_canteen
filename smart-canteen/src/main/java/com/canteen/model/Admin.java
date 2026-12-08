package com.canteen.model;

import java.time.LocalDateTime;

public class Admin extends User {
    public Admin(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
    }

    public Admin(int id, String fullName, String email, String passwordHash, String phone, LocalDateTime createdAt) {
        super(id, fullName, email, passwordHash, phone, createdAt);
    }

    @Override public String getRole() { return "ADMIN"; }
    @Override public String getDashboardTitle() { return "Administrator Console"; }
}

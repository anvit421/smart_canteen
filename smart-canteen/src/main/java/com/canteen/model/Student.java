package com.canteen.model;

import java.time.LocalDateTime;

public class Student extends User {
    public Student(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
    }

    public Student(int id, String fullName, String email, String passwordHash, String phone, LocalDateTime createdAt) {
        super(id, fullName, email, passwordHash, phone, createdAt);
    }

    @Override public String getRole() { return "STUDENT"; }
    @Override public String getDashboardTitle() { return "Student Dashboard"; }
}

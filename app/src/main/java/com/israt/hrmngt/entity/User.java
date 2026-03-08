package com.israt.hrmngt.entity;

public class User {
    public String uid;
    public String email;
    public String name;
    public String role; // "Admin" or "Employee"

    public User() {}

    public User(String uid, String name, String email, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}

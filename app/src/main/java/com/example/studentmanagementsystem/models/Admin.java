package com.example.studentmanagementsystem.models;

import com.example.studentmanagementsystem.utils.Validator;

/** INHERITANCE: Admin IS-A Person, with login credentials added. */
public class Admin extends Person {
    private String username;
    private String password;   // plain text only because this is a local demo project

    public Admin() { super(); }

    public Admin(String name, String email, String phone, String dob, String username, String password) {
        super(name, email, phone, dob);
        setUsername(username);
        setPassword(password);
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setUsername(String username) {
        if (Validator.isEmpty(username)) throw new IllegalArgumentException("Username cannot be empty");
        this.username = username.trim();
    }
    public void setPassword(String password) {
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters");
        this.password = password;
    }

    @Override
    public String getRole() { return "Administrator"; }

    @Override
    public String getDisplayInfo() { return "@" + username + " | " + getEmail(); }
}

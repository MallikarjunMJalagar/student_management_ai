package com.example.studentmanagementsystem.models;

import com.example.studentmanagementsystem.utils.Validator;

/** A course/subject offered by a department. */
public class Course {
    private long id;
    private String code;
    private String name;
    private int credits;
    private String department;

    public Course() { }
    public Course(String code, String name, int credits, String department) {
        setCode(code); setName(name); setCredits(credits); setDepartment(department);
    }

    public long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public String getDepartment() { return department; }

    public void setId(long id) { this.id = id; }
    public void setCode(String code) {
        if (Validator.isEmpty(code)) throw new IllegalArgumentException("Course code cannot be empty");
        this.code = code.trim().toUpperCase();
    }
    public void setName(String name) {
        if (Validator.isEmpty(name)) throw new IllegalArgumentException("Course name cannot be empty");
        this.name = name.trim();
    }
    public void setCredits(int credits) {
        if (credits < 1 || credits > 10) throw new IllegalArgumentException("Credits must be 1 to 10");
        this.credits = credits;
    }
    public void setDepartment(String department) {
        if (Validator.isEmpty(department)) throw new IllegalArgumentException("Select a department");
        this.department = department.trim();
    }

    @Override
    public String toString() { return code + " - " + name; }   // used by spinners
}

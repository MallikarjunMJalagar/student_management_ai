package com.example.studentmanagementsystem.models;

import com.example.studentmanagementsystem.utils.Validator;

/**
 * ABSTRACTION + INHERITANCE: base class for Student and Admin.
 * ENCAPSULATION: fields are private; setters validate before saving.
 */
public abstract class Person {
    private long id;
    private String name;
    private String email;
    private String phone;
    private String dob;

    public Person() { }  // constructor 1: empty (used when reading from the database)

    public Person(String name, String email, String phone, String dob) { // constructor 2
        setName(name);
        setEmail(email);
        setPhone(phone);
        setDob(dob);
    }

    // ----- getters -----
    public long getId()      { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDob()   { return dob; }

    // ----- setters with validation -----
    public void setId(long id) { this.id = id; }

    public void setName(String name) {
        if (Validator.isEmpty(name)) throw new IllegalArgumentException("Name cannot be empty");
        this.name = name.trim();
    }
    public void setEmail(String email) {
        if (!Validator.isValidEmail(email)) throw new IllegalArgumentException("Enter a valid email address");
        this.email = email.trim();
    }
    public void setPhone(String phone) {
        if (!Validator.isValidPhone(phone)) throw new IllegalArgumentException("Phone must be exactly 10 digits");
        this.phone = phone.trim();
    }
    public void setDob(String dob) {
        if (!Validator.isValidDate(dob)) throw new IllegalArgumentException("Select a valid date of birth");
        this.dob = dob.trim();
    }

    // ----- abstract methods: each subclass MUST provide its own version (POLYMORPHISM) -----
    public abstract String getRole();
    public abstract String getDisplayInfo();

    /** Shared (inherited) behaviour: used by both Student and Admin. */
    protected String getInitials() {
        String[] parts = name.split("\\s+");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[parts.length - 1].substring(0, 1);
        return s.toUpperCase();
    }
    public String getAvatarText() { return getInitials(); }
}

package com.example.studentmanagementsystem.models;

import com.example.studentmanagementsystem.utils.Validator;

/** INHERITANCE: Student IS-A Person. Reuses name/email/phone/dob from the parent class. */
public class Student extends Person {
    private String usn;
    private String department;
    private int semester;
    private String section;

    public Student() { super(); }

    public Student(String name, String usn, String email, String phone,
                   String department, int semester, String section, String dob) {
        super(name, email, phone, dob);   // reuse parent constructor
        setUsn(usn);
        setDepartment(department);
        setSemester(semester);
        setSection(section);
    }

    public String getUsn()        { return usn; }
    public String getDepartment() { return department; }
    public int getSemester()      { return semester; }
    public String getSection()    { return section; }

    public void setUsn(String usn) {
        if (!Validator.isValidUsn(usn)) throw new IllegalArgumentException("USN must be 6-15 letters/digits");
        this.usn = usn.trim().toUpperCase();
    }
    public void setDepartment(String department) {
        if (Validator.isEmpty(department)) throw new IllegalArgumentException("Select a department");
        this.department = department.trim();
    }
    public void setSemester(int semester) {
        if (!Validator.isValidSemester(semester)) throw new IllegalArgumentException("Semester must be 1 to 8");
        this.semester = semester;
    }
    public void setSection(String section) {
        if (Validator.isEmpty(section)) throw new IllegalArgumentException("Enter a section");
        this.section = section.trim().toUpperCase();
    }

    @Override
    public String getRole() { return "Student"; }                      // METHOD OVERRIDING

    @Override
    public String getDisplayInfo() {                                   // METHOD OVERRIDING
        return usn + " | " + department + " | Sem " + semester + "-" + section;
    }

    @Override
    public String toString() { return getName() + " (" + usn + ")"; }   // shown in spinners
}

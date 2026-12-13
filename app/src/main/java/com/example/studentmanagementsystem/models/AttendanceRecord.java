package com.example.studentmanagementsystem.models;

/** One attendance entry: a student was Present or Absent on a date. */
public class AttendanceRecord {
    public static final String PRESENT = "Present";
    public static final String ABSENT = "Absent";

    private long id;
    private long studentId;
    private String date;
    private String status;

    public AttendanceRecord() { }
    public AttendanceRecord(long studentId, String date, String status) {
        this.studentId = studentId;
        this.date = date;
        setStatus(status);
    }

    public long getId() { return id; }
    public long getStudentId() { return studentId; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
    public boolean isPresent() { return PRESENT.equals(status); }

    public void setId(long id) { this.id = id; }
    public void setStudentId(long studentId) { this.studentId = studentId; }
    public void setDate(String date) { this.date = date; }
    public void setStatus(String status) {
        if (!PRESENT.equals(status) && !ABSENT.equals(status))
            throw new IllegalArgumentException("Status must be Present or Absent");
        this.status = status;
    }
}

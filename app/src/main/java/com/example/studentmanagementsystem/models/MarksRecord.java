package com.example.studentmanagementsystem.models;

import com.example.studentmanagementsystem.interfaces.Gradable;
import com.example.studentmanagementsystem.utils.GradeCalculator;

/** Marks of one student in one course. Implements the Gradable interface. */
public class MarksRecord implements Gradable {
    private long id;
    private long studentId;
    private long courseId;
    private String courseName;   // filled by JOIN query, for display only
    private double marksObtained;
    private double maxMarks;

    public MarksRecord() { }
    public MarksRecord(long studentId, long courseId, double marksObtained, double maxMarks) {
        this.studentId = studentId;
        this.courseId = courseId;
        setMaxMarks(maxMarks);
        setMarksObtained(marksObtained);
    }

    public long getId() { return id; }
    public long getStudentId() { return studentId; }
    public long getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public double getMarksObtained() { return marksObtained; }
    public double getMaxMarks() { return maxMarks; }

    public void setId(long id) { this.id = id; }
    public void setStudentId(long studentId) { this.studentId = studentId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setMaxMarks(double maxMarks) {
        if (maxMarks <= 0) throw new IllegalArgumentException("Maximum marks must be greater than 0");
        this.maxMarks = maxMarks;
    }
    public void setMarksObtained(double marks) {
        if (marks < 0 || marks > maxMarks) throw new IllegalArgumentException("Marks must be between 0 and " + (int) maxMarks);
        this.marksObtained = marks;
    }

    @Override
    public double calculatePercentage() { return GradeCalculator.percentage(marksObtained, maxMarks); }

    /** METHOD OVERLOADING: same name, different parameters. */
    public double calculatePercentage(double obtained, double max) { return GradeCalculator.percentage(obtained, max); }

    @Override
    public String getGrade() { return GradeCalculator.gradeFor(calculatePercentage()); }
}

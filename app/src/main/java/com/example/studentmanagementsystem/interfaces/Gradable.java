package com.example.studentmanagementsystem.interfaces;

/** Anything that has a score and can be graded (implemented by MarksRecord). */
public interface Gradable {
    double calculatePercentage();
    String getGrade();
}

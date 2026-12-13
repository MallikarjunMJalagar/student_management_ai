package com.example.studentmanagementsystem.utils;

import com.example.studentmanagementsystem.models.MarksRecord;
import java.util.ArrayList;

/** Percentage and grade rules. Note METHOD OVERLOADING: two methods named percentage(). */
public class GradeCalculator {
    private GradeCalculator() { }

    public static double percentage(double obtained, double max) {
        if (max <= 0) return 0;
        return (obtained / max) * 100.0;
    }

    /** Overloaded: overall percentage of a whole list of marks. */
    public static double percentage(ArrayList<MarksRecord> records) {
        double obtained = 0, max = 0;
        for (MarksRecord r : records) { obtained += r.getMarksObtained(); max += r.getMaxMarks(); }
        return percentage(obtained, max);
    }

    public static String gradeFor(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        if (pct >= 40) return "E";
        return "F";
    }
}

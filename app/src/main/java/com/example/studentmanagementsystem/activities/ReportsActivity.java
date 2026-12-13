package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.AttendanceDAO;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.database.MarksDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.ChartHelper;
import com.example.studentmanagementsystem.utils.GradeCalculator;

import com.github.mikephil.charting.charts.BarChart;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

/** Reports: totals, department and semester charts, and a per-student performance summary. */
public class ReportsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        setHeader("Reports & Analytics", false);
        setupBottomNav(R.id.nav_reports);
    }

    @Override
    protected void onResume() { super.onResume(); loadReports(); }

    private void loadReports() {
        try {
            StudentDAO studentDAO = new StudentDAO(this);
            AttendanceDAO attendanceDAO = new AttendanceDAO(this);
            MarksDAO marksDAO = new MarksDAO(this);

            ((TextView) findViewById(R.id.tv_overview)).setText(String.format(Locale.US,
                    "Total students: %d\nTotal courses: %d\nAverage attendance: %.1f%%\nAverage performance: %.1f%% (Grade %s)",
                    studentDAO.getCount(), new CourseDAO(this).getCount(), attendanceDAO.getAveragePercentage(),
                    marksDAO.getAveragePercentage(), GradeCalculator.gradeFor(marksDAO.getAveragePercentage())));

            Map<String, Integer> byDept = studentDAO.countByDepartment();
            Map<String, Integer> bySem = studentDAO.countBySemester();
            ChartHelper.showBar((BarChart) findViewById(R.id.chart_dept), byDept);
            ChartHelper.showBar((BarChart) findViewById(R.id.chart_sem), bySem);

            LinearLayout container = findViewById(R.id.ll_summary);
            container.removeAllViews();
            ArrayList<Student> students = studentDAO.getAll();
            if (students.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No students yet");
                container.addView(empty);
            }
            for (final Student s : students) {
                double att = attendanceDAO.getPercentage(s.getId());
                double pct = marksDAO.getStudentPercentage(s.getId());
                View row = LayoutInflater.from(this).inflate(R.layout.item_report_row, container, false);
                ((TextView) row.findViewById(R.id.tv_r_name)).setText(s.getName() + " (" + s.getUsn() + ")");
                ((TextView) row.findViewById(R.id.tv_r_att)).setText(String.format(Locale.US, "Attendance %.1f%%  |  Marks %.1f%%", att, pct));
                TextView grade = row.findViewById(R.id.tv_r_grade);
                String g = GradeCalculator.gradeFor(pct);
                grade.setText("F".equals(g) ? "F" : g);
                grade.setTextColor(Color.parseColor("F".equals(g) ? "#E74C3C" : "#2F80FF"));
                row.setOnClickListener(v -> startActivity(new Intent(this, StudentDetailsActivity.class).putExtra("student_id", s.getId())));
                container.addView(row);
            }
        } catch (Exception e) {
            toast("Could not load reports: " + e.getMessage());
        }
    }
}

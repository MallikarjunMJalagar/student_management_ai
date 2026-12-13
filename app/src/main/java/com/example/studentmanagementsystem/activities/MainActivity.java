package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.AdminDAO;
import com.example.studentmanagementsystem.database.AttendanceDAO;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.database.MarksDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Admin;
import com.example.studentmanagementsystem.models.Person;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.ChartHelper;
import com.example.studentmanagementsystem.utils.SessionManager;

import com.github.mikephil.charting.charts.PieChart;

import java.util.ArrayList;
import java.util.Locale;

/** Dashboard: statistics cards, department chart and recently added students. */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setHeader("Dashboard", false);
        setupBottomNav(R.id.nav_home);
    }

    @Override
    protected void onResume() {   // refresh every time we come back so numbers stay up to date
        super.onResume();
        loadDashboard();
    }

    private void loadDashboard() {
        try {
            StudentDAO studentDAO = new StudentDAO(this);
            Admin admin = new AdminDAO(this).getById(new SessionManager(this).getAdminId());
            if (admin != null) {
                Person p = admin;
                ((TextView) findViewById(R.id.tv_greeting)).setText("Hello, " + p.getName() + " (" + p.getRole() + ")");
            }
            ((TextView) findViewById(R.id.tv_total_students)).setText(String.valueOf(studentDAO.getCount()));
            ((TextView) findViewById(R.id.tv_total_courses)).setText(String.valueOf(new CourseDAO(this).getCount()));
            ((TextView) findViewById(R.id.tv_avg_attendance)).setText(String.format(Locale.US, "%.1f%%", new AttendanceDAO(this).getAveragePercentage()));
            ((TextView) findViewById(R.id.tv_avg_performance)).setText(String.format(Locale.US, "%.1f%%", new MarksDAO(this).getAveragePercentage()));
            ChartHelper.showPie((PieChart) findViewById(R.id.chart_dept), studentDAO.countByDepartment());

            LinearLayout container = findViewById(R.id.ll_recent);
            container.removeAllViews();
            ArrayList<Student> recent = studentDAO.getRecent(5);
            if (recent.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No students added yet");
                container.addView(empty);
            }
            for (final Student s : recent) {
                View row = LayoutInflater.from(this).inflate(R.layout.item_student, container, false);
                ((TextView) row.findViewById(R.id.tv_avatar)).setText(s.getAvatarText());
                ((TextView) row.findViewById(R.id.tv_name)).setText(s.getName());
                ((TextView) row.findViewById(R.id.tv_info)).setText(s.getDisplayInfo());
                row.setOnClickListener(v -> startActivity(new Intent(this, StudentDetailsActivity.class).putExtra("student_id", s.getId())));
                container.addView(row);
            }
        } catch (Exception e) {
            toast("Could not load dashboard: " + e.getMessage());
        }
    }
}

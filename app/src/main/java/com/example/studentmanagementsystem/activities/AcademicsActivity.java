package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;

import com.example.studentmanagementsystem.R;

/** Hub screen: links to Attendance, Marks and Course management. */
public class AcademicsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_academics);
        setHeader("Academics", false);
        setupBottomNav(R.id.nav_academics);
        findViewById(R.id.card_attendance).setOnClickListener(v -> startActivity(new Intent(this, AttendanceActivity.class)));
        findViewById(R.id.card_marks).setOnClickListener(v -> startActivity(new Intent(this, MarksActivity.class)));
        findViewById(R.id.card_courses).setOnClickListener(v -> startActivity(new Intent(this, CourseActivity.class)));
    }
}

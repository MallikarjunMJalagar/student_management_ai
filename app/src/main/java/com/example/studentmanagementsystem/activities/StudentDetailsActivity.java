package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.AttendanceDAO;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.database.MarksDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.MarksRecord;
import com.example.studentmanagementsystem.models.Person;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.GradeCalculator;

import java.util.ArrayList;
import java.util.Locale;

/** Full profile of one student: details, attendance, marks, grade and courses. */
public class StudentDetailsActivity extends BaseActivity {
    private long studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);
        setHeader("Student Profile", true);
        studentId = getIntent().getLongExtra("student_id", -1);
        findViewById(R.id.btn_edit).setOnClickListener(v ->
                startActivity(new Intent(this, EditStudentActivity.class).putExtra("student_id", studentId)));
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() { super.onResume(); loadStudent(); }

    private void loadStudent() {
        Student s = new StudentDAO(this).getById(studentId);
        if (s == null) { finish(); return; }

        Person p = s;   // polymorphism: same call works for Student and Admin
        bindPerson(p, (TextView) findViewById(R.id.tv_avatar), (TextView) findViewById(R.id.tv_name),
                (TextView) findViewById(R.id.tv_role), (TextView) findViewById(R.id.tv_info));

        ((TextView) findViewById(R.id.tv_details)).setText("USN: " + s.getUsn() + "\nEmail: " + s.getEmail()
                + "\nPhone: " + s.getPhone() + "\nDepartment: " + s.getDepartment() + "\nSemester: " + s.getSemester()
                + "\nSection: " + s.getSection() + "\nDate of birth: " + s.getDob());

        double att = new AttendanceDAO(this).getPercentage(studentId);
        ArrayList<MarksRecord> marks = new MarksDAO(this).getForStudent(studentId);
        double pct = GradeCalculator.percentage(marks);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Attendance: %.1f%%\nAcademic performance: %.1f%%  (Grade %s)\n\nCourses:", att, pct, GradeCalculator.gradeFor(pct)));
        ArrayList<Course> courses = new CourseDAO(this).getForStudent(studentId);
        if (courses.isEmpty()) sb.append("\n  (none)");
        for (Course c : courses) sb.append("\n  - ").append(c.toString());
        sb.append("\n\nMarks:");
        if (marks.isEmpty()) sb.append("\n  (none)");
        for (MarksRecord m : marks)
            sb.append(String.format(Locale.US, "\n  - %s: %.0f/%.0f (%s)", m.getCourseName(), m.getMarksObtained(), m.getMaxMarks(), m.getGrade()));
        ((TextView) findViewById(R.id.tv_academic)).setText(sb.toString());
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete student?")
                .setMessage("This also deletes the student's attendance and marks.")
                .setPositiveButton("Delete", (d, w) -> {
                    new StudentDAO(this).delete(studentId);
                    toast("Student deleted");
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

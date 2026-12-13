package com.example.studentmanagementsystem.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.adapters.MarksAdapter;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.database.MarksDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.MarksRecord;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.GradeCalculator;
import com.example.studentmanagementsystem.utils.Validator;

import java.util.ArrayList;
import java.util.Locale;

/** Enter marks per student per course; shows total, percentage and grade. */
public class MarksActivity extends BaseActivity {
    private MarksDAO marksDAO;
    private CourseDAO courseDAO;
    private Spinner spStudent, spCourse;
    private EditText etMarks, etMax;
    private TextView tvSummary, tvEmpty;
    private MarksAdapter adapter;
    private boolean hasStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_marks);
        setHeader("Marks Management", true);

        marksDAO = new MarksDAO(this);
        courseDAO = new CourseDAO(this);
        spStudent = findViewById(R.id.sp_student);
        spCourse = findViewById(R.id.sp_course);
        etMarks = findViewById(R.id.et_marks);
        etMax = findViewById(R.id.et_max);
        tvSummary = findViewById(R.id.tv_summary);
        tvEmpty = findViewById(R.id.tv_empty);

        ArrayList<Student> students = new StudentDAO(this).getAll();
        hasStudents = !students.isEmpty();
        spStudent.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, students));

        RecyclerView rv = findViewById(R.id.rv_marks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MarksAdapter(new ArrayList<>(), this::confirmDelete);
        rv.setAdapter(adapter);

        spStudent.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { onStudentChanged(); }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
        findViewById(R.id.btn_save).setOnClickListener(v -> save());
        onStudentChanged();
    }

    /** Only the courses the selected student is enrolled in can be graded. */
    private void onStudentChanged() {
        if (!hasStudents) { tvSummary.setText("No students yet"); tvEmpty.setVisibility(View.VISIBLE); return; }
        Student s = (Student) spStudent.getSelectedItem();
        ArrayList<Course> courses = courseDAO.getForStudent(s.getId());
        spCourse.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, courses));
        refresh();
    }

    private void save() {
        if (!hasStudents) { toast("No students available"); return; }
        Course course = (Course) spCourse.getSelectedItem();
        if (course == null) { toast("This student has no courses. Edit the student to add courses."); return; }
        if (Validator.isEmpty(etMarks.getText().toString()) || Validator.isEmpty(etMax.getText().toString())) {
            toast("Enter marks and maximum marks");
            return;
        }
        try {
            Student s = (Student) spStudent.getSelectedItem();
            double obtained = Double.parseDouble(etMarks.getText().toString().trim());
            double max = Double.parseDouble(etMax.getText().toString().trim());
            long id = marksDAO.add(new MarksRecord(s.getId(), course.getId(), obtained, max));
            toast(id > 0 ? "Marks saved" : "Could not save marks");
            etMarks.setText("");
            refresh();
        } catch (NumberFormatException e) {
            toast("Enter valid numbers");
        } catch (IllegalArgumentException e) {
            toast(e.getMessage());
        }
    }

    private void refresh() {
        Student s = (Student) spStudent.getSelectedItem();
        if (s == null) return;
        ArrayList<MarksRecord> list = marksDAO.getForStudent(s.getId());
        double total = 0, max = 0;
        for (MarksRecord r : list) { total += r.getMarksObtained(); max += r.getMaxMarks(); }
        double pct = GradeCalculator.percentage(total, max);   // overloaded method (double, double)
        tvSummary.setText(list.isEmpty() ? "No marks yet"
                : String.format(Locale.US, "Total: %.0f / %.0f   |   %.1f%%   |   Grade %s", total, max, pct, GradeCalculator.gradeFor(pct)));
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(final MarksRecord r) {
        new AlertDialog.Builder(this).setTitle("Delete marks?").setMessage(r.getCourseName())
                .setPositiveButton("Delete", (d, w) -> { marksDAO.delete(r.getId()); refresh(); })
                .setNegativeButton("Cancel", null).show();
    }
}

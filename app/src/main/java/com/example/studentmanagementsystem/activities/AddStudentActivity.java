package com.example.studentmanagementsystem.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.Constants;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Add Student form. EditStudentActivity INHERITS this class and only changes two methods
 * (isEditMode and getStudentId) - code reuse through inheritance.
 */
public class AddStudentActivity extends BaseActivity {
    private EditText etName, etUsn, etEmail, etPhone, etSection;
    private TextView etDob;
    private Spinner spDept, spSem;
    private Button btnCourses;
    private StudentDAO studentDAO;
    private ArrayList<Course> allCourses;
    private boolean[] checked;

    protected boolean isEditMode() { return false; }          // overridden in EditStudentActivity
    protected long getStudentId() { return -1; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_form);
        setHeader(isEditMode() ? "Edit Student" : "Add Student", true);

        studentDAO = new StudentDAO(this);
        etName = findViewById(R.id.et_name);
        etUsn = findViewById(R.id.et_usn);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etSection = findViewById(R.id.et_section);
        etDob = findViewById(R.id.et_dob);
        spDept = findViewById(R.id.sp_department);
        spSem = findViewById(R.id.sp_semester);
        btnCourses = findViewById(R.id.btn_courses);

        spDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Constants.DEPARTMENTS));
        spSem.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Constants.SEMESTERS));
        etDob.setOnClickListener(v -> pickDate(etDob));

        allCourses = new CourseDAO(this).getAll();
        checked = new boolean[allCourses.size()];
        btnCourses.setOnClickListener(v -> showCourseDialog());

        if (isEditMode()) fillForm();
        updateCourseButton();
        findViewById(R.id.btn_save).setOnClickListener(v -> save());
    }

    /** Edit mode: copy the stored student into the form fields. */
    private void fillForm() {
        Student s = studentDAO.getById(getStudentId());
        if (s == null) { toast("Student not found"); finish(); return; }
        etName.setText(s.getName());
        etUsn.setText(s.getUsn());
        etEmail.setText(s.getEmail());
        etPhone.setText(s.getPhone());
        etSection.setText(s.getSection());
        etDob.setText(s.getDob());
        spDept.setSelection(Math.max(0, Arrays.asList(Constants.DEPARTMENTS).indexOf(s.getDepartment())));
        spSem.setSelection(Math.max(0, s.getSemester() - 1));
        ArrayList<Long> enrolled = studentDAO.getCourseIds(s.getId());
        for (int i = 0; i < allCourses.size(); i++) checked[i] = enrolled.contains(allCourses.get(i).getId());
    }

    private void showCourseDialog() {
        if (allCourses.isEmpty()) { toast("Add courses first (Academics > Course Management)"); return; }
        String[] names = new String[allCourses.size()];
        for (int i = 0; i < names.length; i++) names[i] = allCourses.get(i).toString();
        new AlertDialog.Builder(this)
                .setTitle("Select courses")
                .setMultiChoiceItems(names, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("OK", (d, w) -> updateCourseButton())
                .show();
    }

    private ArrayList<Long> selectedCourseIds() {
        ArrayList<Long> ids = new ArrayList<>();
        for (int i = 0; i < checked.length; i++) if (checked[i]) ids.add(allCourses.get(i).getId());
        return ids;
    }

    private void updateCourseButton() { btnCourses.setText("Courses selected: " + selectedCourseIds().size()); }

    private void save() {
        try {
            Student s = isEditMode() ? studentDAO.getById(getStudentId()) : new Student();
            if (s == null) { toast("Student not found"); return; }
            // each setter validates and throws IllegalArgumentException for bad input
            s.setName(etName.getText().toString());
            s.setUsn(etUsn.getText().toString());
            s.setEmail(etEmail.getText().toString());
            s.setPhone(etPhone.getText().toString());
            s.setDepartment(spDept.getSelectedItem().toString());
            s.setSemester(Integer.parseInt(spSem.getSelectedItem().toString()));
            s.setSection(etSection.getText().toString());
            s.setDob(etDob.getText().toString());

            if (studentDAO.isUsnTaken(s.getUsn(), isEditMode() ? s.getId() : -1)) {
                etUsn.setError("This USN already exists");
                return;
            }
            long id = s.getId();
            boolean ok;
            if (isEditMode()) ok = studentDAO.update(s) > 0;
            else { id = studentDAO.add(s); ok = id > 0; }
            if (!ok) { toast("Could not save student"); return; }

            studentDAO.setCourses(id, selectedCourseIds());
            toast(isEditMode() ? "Student updated" : "Student added");
            finish();
        } catch (IllegalArgumentException e) {
            toast(e.getMessage());
        } catch (Exception e) {
            toast("Error: " + e.getMessage());
        }
    }
}

package com.example.studentmanagementsystem.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.adapters.CourseAdapter;
import com.example.studentmanagementsystem.database.CourseDAO;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.utils.Constants;

import java.util.ArrayList;
import java.util.Arrays;

/** Add, edit, delete and view courses. */
public class CourseActivity extends BaseActivity {
    private CourseDAO courseDAO;
    private CourseAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course);
        setHeader("Course Management", true);

        courseDAO = new CourseDAO(this);
        tvEmpty = findViewById(R.id.tv_empty);
        RecyclerView rv = findViewById(R.id.rv_courses);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CourseAdapter(new ArrayList<>(), new CourseAdapter.Listener() {
            @Override public void onEdit(Course c) { showDialog(c); }
            @Override public void onDelete(Course c) { confirmDelete(c); }
        });
        rv.setAdapter(adapter);
        findViewById(R.id.fab_add_course).setOnClickListener(v -> showDialog(null));
        refresh();
    }

    private void refresh() {
        ArrayList<Course> list = courseDAO.getAll();
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** existing == null means "add new course", otherwise "edit this course". */
    private void showDialog(final Course existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_course, null);
        final EditText etCode = view.findViewById(R.id.et_code);
        final EditText etName = view.findViewById(R.id.et_course_name);
        final EditText etCredits = view.findViewById(R.id.et_credits);
        final Spinner spDept = view.findViewById(R.id.sp_course_dept);
        spDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Constants.DEPARTMENTS));
        if (existing != null) {
            etCode.setText(existing.getCode());
            etName.setText(existing.getName());
            etCredits.setText(String.valueOf(existing.getCredits()));
            spDept.setSelection(Math.max(0, Arrays.asList(Constants.DEPARTMENTS).indexOf(existing.getDepartment())));
        }
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Course" : "Edit Course")
                .setView(view)
                .setPositiveButton("Save", null)    // set below so the dialog stays open on errors
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                Course c = existing != null ? existing : new Course();
                c.setCode(etCode.getText().toString());
                c.setName(etName.getText().toString());
                c.setCredits(Integer.parseInt(etCredits.getText().toString().trim()));
                c.setDepartment(spDept.getSelectedItem().toString());
                boolean ok = existing != null ? courseDAO.update(c) > 0 : courseDAO.add(c) > 0;
                if (!ok) { toast("Could not save (course code must be unique)"); return; }
                dialog.dismiss();
                toast("Course saved");
                refresh();
            } catch (NumberFormatException e) {
                toast("Credits must be a number");
            } catch (IllegalArgumentException e) {
                toast(e.getMessage());
            }
        });
    }

    private void confirmDelete(final Course c) {
        new AlertDialog.Builder(this).setTitle("Delete course?")
                .setMessage(c.toString() + "\nMarks entered for this course will also be removed.")
                .setPositiveButton("Delete", (d, w) -> { courseDAO.delete(c.getId()); toast("Course deleted"); refresh(); })
                .setNegativeButton("Cancel", null).show();
    }
}

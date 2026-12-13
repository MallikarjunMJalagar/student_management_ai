package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.adapters.StudentAdapter;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.Validator;

import java.util.ArrayList;

/** Student list with live search by name or USN. */
public class StudentListActivity extends BaseActivity {
    private StudentDAO studentDAO;
    private StudentAdapter adapter;
    private EditText etSearch;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        setHeader("Students", false);
        setupBottomNav(R.id.nav_students);

        studentDAO = new StudentDAO(this);
        etSearch = findViewById(R.id.et_search);
        tvEmpty = findViewById(R.id.tv_empty);

        RecyclerView rv = findViewById(R.id.rv_students);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(new ArrayList<>(), s ->
                startActivity(new Intent(this, StudentDetailsActivity.class).putExtra("student_id", s.getId())));
        rv.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { loadStudents(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        findViewById(R.id.fab_add).setOnClickListener(v -> startActivity(new Intent(this, AddStudentActivity.class)));
    }

    @Override
    protected void onResume() { super.onResume(); loadStudents(); }

    private void loadStudents() {
        String q = etSearch.getText().toString();
        ArrayList<Student> list = Validator.isEmpty(q) ? studentDAO.getAll() : studentDAO.search(q);
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

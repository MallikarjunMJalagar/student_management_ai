package com.example.studentmanagementsystem.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.adapters.AttendanceAdapter;
import com.example.studentmanagementsystem.database.AttendanceDAO;
import com.example.studentmanagementsystem.database.StudentDAO;
import com.example.studentmanagementsystem.models.AttendanceRecord;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.DateUtils;

import java.util.ArrayList;
import java.util.Locale;

/** Mark attendance for a student on a date, view history and attendance percentage. */
public class AttendanceActivity extends BaseActivity {
    private AttendanceDAO attendanceDAO;
    private Spinner spStudent;
    private Button btnDate;
    private RadioGroup rgStatus;
    private TextView tvPercentage, tvEmpty;
    private AttendanceAdapter adapter;
    private boolean hasStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);
        setHeader("Attendance", true);

        attendanceDAO = new AttendanceDAO(this);
        spStudent = findViewById(R.id.sp_student);
        btnDate = findViewById(R.id.btn_date);
        rgStatus = findViewById(R.id.rg_status);
        tvPercentage = findViewById(R.id.tv_percentage);
        tvEmpty = findViewById(R.id.tv_empty);

        ArrayList<Student> students = new StudentDAO(this).getAll();
        hasStudents = !students.isEmpty();
        spStudent.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, students));

        btnDate.setText(DateUtils.today());
        btnDate.setOnClickListener(v -> pickDate(btnDate));

        RecyclerView rv = findViewById(R.id.rv_history);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(new ArrayList<>(), this::confirmDelete);
        rv.setAdapter(adapter);

        spStudent.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { refresh(); }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
        findViewById(R.id.btn_save).setOnClickListener(v -> save());
        refresh();
    }

    private void save() {
        if (!hasStudents) { toast("No students available. Add a student first."); return; }
        try {
            Student s = (Student) spStudent.getSelectedItem();
            String status = rgStatus.getCheckedRadioButtonId() == R.id.rb_present ? AttendanceRecord.PRESENT : AttendanceRecord.ABSENT;
            long id = attendanceDAO.add(new AttendanceRecord(s.getId(), btnDate.getText().toString(), status));
            toast(id > 0 ? "Attendance saved" : "Could not save attendance");
            refresh();
        } catch (Exception e) {
            toast("Error: " + e.getMessage());
        }
    }

    private void refresh() {
        if (!hasStudents) { tvPercentage.setText("No students yet"); tvEmpty.setVisibility(View.VISIBLE); return; }
        Student s = (Student) spStudent.getSelectedItem();
        ArrayList<AttendanceRecord> list = attendanceDAO.getForStudent(s.getId());
        int present = 0;
        for (AttendanceRecord r : list) if (r.isPresent()) present++;
        tvPercentage.setText(String.format(Locale.US, "Attendance: %.1f%%  (%d present of %d days)",
                attendanceDAO.getPercentage(s.getId()), present, list.size()));
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(final AttendanceRecord r) {
        new AlertDialog.Builder(this).setTitle("Delete record?").setMessage(r.getDate() + " - " + r.getStatus())
                .setPositiveButton("Delete", (d, w) -> { attendanceDAO.delete(r.getId()); refresh(); })
                .setNegativeButton("Cancel", null).show();
    }
}

package com.example.studentmanagementsystem.activities;

/** Edit Student screen = the Add Student screen in "edit mode" (INHERITANCE + METHOD OVERRIDING). */
public class EditStudentActivity extends AddStudentActivity {
    @Override
    protected boolean isEditMode() { return true; }

    @Override
    protected long getStudentId() { return getIntent().getLongExtra("student_id", -1); }
}

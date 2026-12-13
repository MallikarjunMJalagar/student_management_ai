package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;

import com.example.studentmanagementsystem.interfaces.Manageable;
import com.example.studentmanagementsystem.models.Course;

import java.util.ArrayList;

/** All SQL for the Courses table. */
public class CourseDAO implements Manageable<Course> {
    private final DatabaseHelper helper;

    public CourseDAO(Context context) { helper = DatabaseHelper.getInstance(context); }

    private ContentValues toValues(Course c) {
        ContentValues v = new ContentValues();
        v.put("code", c.getCode());
        v.put("name", c.getName());
        v.put("credits", c.getCredits());
        v.put("department", c.getDepartment());
        return v;
    }

    private Course fromCursor(Cursor c) {
        Course course = new Course();
        course.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        course.setCode(c.getString(c.getColumnIndexOrThrow("code")));
        course.setName(c.getString(c.getColumnIndexOrThrow("name")));
        course.setCredits(c.getInt(c.getColumnIndexOrThrow("credits")));
        course.setDepartment(c.getString(c.getColumnIndexOrThrow("department")));
        return course;
    }

    @Override
    public long add(Course c) {
        try { return helper.getWritableDatabase().insertOrThrow(DatabaseHelper.T_COURSES, null, toValues(c)); }
        catch (SQLiteException e) { return -1; }   // duplicate code
    }

    @Override
    public int update(Course c) {
        try {
            return helper.getWritableDatabase().update(DatabaseHelper.T_COURSES, toValues(c),
                    "id=?", new String[]{String.valueOf(c.getId())});
        } catch (SQLiteException e) { return 0; }
    }

    @Override
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_COURSES, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public ArrayList<Course> getAll() { return query(null, null); }

    @Override
    public Course getById(long id) {
        ArrayList<Course> l = query("id=?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    /** Courses a student is enrolled in. */
    public ArrayList<Course> getForStudent(long studentId) {
        return query("id IN (SELECT course_id FROM " + DatabaseHelper.T_STUDENT_COURSES + " WHERE student_id=?)",
                new String[]{String.valueOf(studentId)});
    }

    public int getCount() {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.T_COURSES, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    private ArrayList<Course> query(String where, String[] args) {
        ArrayList<Course> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_COURSES, null, where, args, null, null, "code ASC");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}

package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import com.example.studentmanagementsystem.interfaces.Manageable;
import com.example.studentmanagementsystem.models.MarksRecord;
import com.example.studentmanagementsystem.utils.GradeCalculator;

import java.util.ArrayList;

/** All SQL for the Marks table. One row per (student, course); saving again replaces it. */
public class MarksDAO implements Manageable<MarksRecord> {
    private final DatabaseHelper helper;
    private static final String SELECT = "SELECT m.id, m.student_id, m.course_id, m.marks_obtained, m.max_marks, c.name AS course_name FROM "
            + DatabaseHelper.T_MARKS + " m JOIN " + DatabaseHelper.T_COURSES + " c ON c.id = m.course_id ";

    public MarksDAO(Context context) { helper = DatabaseHelper.getInstance(context); }

    private MarksRecord fromCursor(Cursor c) {
        MarksRecord r = new MarksRecord();
        r.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        r.setStudentId(c.getLong(c.getColumnIndexOrThrow("student_id")));
        r.setCourseId(c.getLong(c.getColumnIndexOrThrow("course_id")));
        r.setCourseName(c.getString(c.getColumnIndexOrThrow("course_name")));
        r.setMaxMarks(c.getDouble(c.getColumnIndexOrThrow("max_marks")));
        r.setMarksObtained(c.getDouble(c.getColumnIndexOrThrow("marks_obtained")));
        return r;
    }

    @Override
    public long add(MarksRecord r) {
        ContentValues v = new ContentValues();
        v.put("student_id", r.getStudentId());
        v.put("course_id", r.getCourseId());
        v.put("marks_obtained", r.getMarksObtained());
        v.put("max_marks", r.getMaxMarks());
        try {
            return helper.getWritableDatabase().insertWithOnConflict(DatabaseHelper.T_MARKS, null, v, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (SQLiteException e) { return -1; }
    }

    @Override
    public int update(MarksRecord r) {
        ContentValues v = new ContentValues();
        v.put("marks_obtained", r.getMarksObtained());
        v.put("max_marks", r.getMaxMarks());
        return helper.getWritableDatabase().update(DatabaseHelper.T_MARKS, v, "id=?", new String[]{String.valueOf(r.getId())});
    }

    @Override
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_MARKS, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public ArrayList<MarksRecord> getAll() { return query("", null); }

    @Override
    public MarksRecord getById(long id) {
        ArrayList<MarksRecord> l = query("WHERE m.id=? ", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    public ArrayList<MarksRecord> getForStudent(long studentId) {
        return query("WHERE m.student_id=? ", new String[]{String.valueOf(studentId)});
    }

    /** Overall percentage of one student (total obtained / total maximum). */
    public double getStudentPercentage(long studentId) {
        return GradeCalculator.percentage(getForStudent(studentId));
    }

    /** Average academic performance of everyone (total obtained / total maximum). */
    public double getAveragePercentage() {
        return GradeCalculator.percentage(getAll());
    }

    private ArrayList<MarksRecord> query(String where, String[] args) {
        ArrayList<MarksRecord> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(SELECT + where + "ORDER BY c.code", args);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}

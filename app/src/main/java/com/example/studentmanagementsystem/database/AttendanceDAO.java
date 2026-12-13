package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import com.example.studentmanagementsystem.interfaces.Manageable;
import com.example.studentmanagementsystem.models.AttendanceRecord;

import java.util.ArrayList;

/** All SQL for the Attendance table. Marking the same student+date twice replaces the old entry. */
public class AttendanceDAO implements Manageable<AttendanceRecord> {
    private final DatabaseHelper helper;

    public AttendanceDAO(Context context) { helper = DatabaseHelper.getInstance(context); }

    private AttendanceRecord fromCursor(Cursor c) {
        AttendanceRecord r = new AttendanceRecord();
        r.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        r.setStudentId(c.getLong(c.getColumnIndexOrThrow("student_id")));
        r.setDate(c.getString(c.getColumnIndexOrThrow("date")));
        r.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        return r;
    }

    @Override
    public long add(AttendanceRecord r) {
        ContentValues v = new ContentValues();
        v.put("student_id", r.getStudentId());
        v.put("date", r.getDate());
        v.put("status", r.getStatus());
        try {
            return helper.getWritableDatabase().insertWithOnConflict(DatabaseHelper.T_ATTENDANCE, null, v,
                    SQLiteDatabase.CONFLICT_REPLACE);
        } catch (SQLiteException e) { return -1; }
    }

    @Override
    public int update(AttendanceRecord r) {
        ContentValues v = new ContentValues();
        v.put("date", r.getDate());
        v.put("status", r.getStatus());
        return helper.getWritableDatabase().update(DatabaseHelper.T_ATTENDANCE, v, "id=?", new String[]{String.valueOf(r.getId())});
    }

    @Override
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_ATTENDANCE, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public ArrayList<AttendanceRecord> getAll() { return query(null, null); }

    @Override
    public AttendanceRecord getById(long id) {
        ArrayList<AttendanceRecord> l = query("id=?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    /** Attendance history of one student, newest first. */
    public ArrayList<AttendanceRecord> getForStudent(long studentId) {
        return query("student_id=?", new String[]{String.valueOf(studentId)});
    }

    /** Attendance % of one student = present days / total days * 100 (0 if no records). */
    public double getPercentage(long studentId) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*), SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) FROM "
                + DatabaseHelper.T_ATTENDANCE + " WHERE student_id=?", new String[]{String.valueOf(studentId)});
        double pct = 0;
        if (c.moveToFirst() && c.getInt(0) > 0) pct = c.getInt(1) * 100.0 / c.getInt(0);
        c.close();
        return pct;
    }

    /** Average attendance % across all students who have records. */
    public double getAveragePercentage() {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*), SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) FROM "
                + DatabaseHelper.T_ATTENDANCE, null);
        double pct = 0;
        if (c.moveToFirst() && c.getInt(0) > 0) pct = c.getInt(1) * 100.0 / c.getInt(0);
        c.close();
        return pct;
    }

    private ArrayList<AttendanceRecord> query(String where, String[] args) {
        ArrayList<AttendanceRecord> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_ATTENDANCE, null, where, args, null, null, "date DESC");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}

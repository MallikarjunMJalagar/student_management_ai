package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import com.example.studentmanagementsystem.interfaces.Manageable;
import com.example.studentmanagementsystem.models.Student;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** All SQL for the Students table (and student-course links). Implements Manageable. */
public class StudentDAO implements Manageable<Student> {
    private final DatabaseHelper helper;

    public StudentDAO(Context context) { helper = DatabaseHelper.getInstance(context); }

    private ContentValues toValues(Student s) {
        ContentValues v = new ContentValues();
        v.put("name", s.getName());
        v.put("usn", s.getUsn());
        v.put("email", s.getEmail());
        v.put("phone", s.getPhone());
        v.put("department", s.getDepartment());
        v.put("semester", s.getSemester());
        v.put("section", s.getSection());
        v.put("dob", s.getDob());
        return v;
    }

    private Student fromCursor(Cursor c) {
        Student s = new Student();
        s.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        s.setName(c.getString(c.getColumnIndexOrThrow("name")));
        s.setUsn(c.getString(c.getColumnIndexOrThrow("usn")));
        s.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        s.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        s.setDepartment(c.getString(c.getColumnIndexOrThrow("department")));
        s.setSemester(c.getInt(c.getColumnIndexOrThrow("semester")));
        s.setSection(c.getString(c.getColumnIndexOrThrow("section")));
        s.setDob(c.getString(c.getColumnIndexOrThrow("dob")));
        return s;
    }

    @Override
    public long add(Student s) {
        try {
            return helper.getWritableDatabase().insertOrThrow(DatabaseHelper.T_STUDENTS, null, toValues(s));
        } catch (SQLiteException e) {   // e.g. duplicate USN
            return -1;
        }
    }

    @Override
    public int update(Student s) {
        try {
            return helper.getWritableDatabase().update(DatabaseHelper.T_STUDENTS, toValues(s),
                    "id=?", new String[]{String.valueOf(s.getId())});
        } catch (SQLiteException e) {
            return 0;
        }
    }

    @Override
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_STUDENTS, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public ArrayList<Student> getAll() { return query(null, null, "name ASC", null); }

    @Override
    public Student getById(long id) {
        ArrayList<Student> list = query("id=?", new String[]{String.valueOf(id)}, null, "1");
        return list.isEmpty() ? null : list.get(0);
    }

    /** Search by name or USN (partial match). */
    public ArrayList<Student> search(String text) {
        String like = "%" + text.trim() + "%";
        return query("name LIKE ? OR usn LIKE ?", new String[]{like, like}, "name ASC", null);
    }

    public ArrayList<Student> getRecent(int limit) { return query(null, null, "id DESC", String.valueOf(limit)); }

    /** True if another student already uses this USN (excludeId = student being edited, or -1 when adding). */
    public boolean isUsnTaken(String usn, long excludeId) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id FROM " + DatabaseHelper.T_STUDENTS + " WHERE usn=? AND id<>?",
                new String[]{usn.trim().toUpperCase(), String.valueOf(excludeId)});
        boolean taken = c.getCount() > 0;
        c.close();
        return taken;
    }

    public int getCount() {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.T_STUDENTS, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    public Map<String, Integer> countByDepartment() { return groupCount("department"); }
    public Map<String, Integer> countBySemester()   { return groupCount("semester"); }

    private Map<String, Integer> groupCount(String column) {
        Map<String, Integer> map = new LinkedHashMap<>();
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT " + column + ", COUNT(*) FROM "
                + DatabaseHelper.T_STUDENTS + " GROUP BY " + column + " ORDER BY " + column, null);
        while (c.moveToNext()) map.put(c.getString(0), c.getInt(1));
        c.close();
        return map;
    }

    // ----- student <-> course association -----
    public ArrayList<Long> getCourseIds(long studentId) {
        ArrayList<Long> ids = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT course_id FROM "
                + DatabaseHelper.T_STUDENT_COURSES + " WHERE student_id=?", new String[]{String.valueOf(studentId)});
        while (c.moveToNext()) ids.add(c.getLong(0));
        c.close();
        return ids;
    }

    /** Replaces the student's enrolled courses with the given list. */
    public void setCourses(long studentId, ArrayList<Long> courseIds) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.T_STUDENT_COURSES, "student_id=?", new String[]{String.valueOf(studentId)});
            for (Long cid : courseIds) {
                ContentValues v = new ContentValues();
                v.put("student_id", studentId);
                v.put("course_id", cid);
                db.insert(DatabaseHelper.T_STUDENT_COURSES, null, v);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private ArrayList<Student> query(String where, String[] args, String orderBy, String limit) {
        ArrayList<Student> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_STUDENTS, null, where, args, null, null, orderBy, limit);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}

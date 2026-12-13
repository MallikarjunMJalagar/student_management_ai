package com.example.studentmanagementsystem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;

import com.example.studentmanagementsystem.interfaces.Manageable;
import com.example.studentmanagementsystem.models.Admin;

import java.util.ArrayList;

/** All SQL for the Admin table, including login checking. */
public class AdminDAO implements Manageable<Admin> {
    private final DatabaseHelper helper;

    public AdminDAO(Context context) { helper = DatabaseHelper.getInstance(context); }

    private Admin fromCursor(Cursor c) {
        Admin a = new Admin();
        a.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        a.setName(c.getString(c.getColumnIndexOrThrow("full_name")));
        a.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        a.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        a.setDob(c.getString(c.getColumnIndexOrThrow("dob")));
        a.setUsername(c.getString(c.getColumnIndexOrThrow("username")));
        a.setPassword(c.getString(c.getColumnIndexOrThrow("password")));
        return a;
    }

    /** Returns the Admin if username+password match, otherwise null. */
    public Admin login(String username, String password) {
        ArrayList<Admin> l = query("username=? AND password=?", new String[]{username.trim(), password});
        return l.isEmpty() ? null : l.get(0);
    }

    @Override
    public long add(Admin a) {
        try { return helper.getWritableDatabase().insertOrThrow(DatabaseHelper.T_ADMIN, null, toValues(a)); }
        catch (SQLiteException e) { return -1; }
    }

    @Override
    public int update(Admin a) {
        try {
            return helper.getWritableDatabase().update(DatabaseHelper.T_ADMIN, toValues(a), "id=?", new String[]{String.valueOf(a.getId())});
        } catch (SQLiteException e) { return 0; }
    }

    @Override
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_ADMIN, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public ArrayList<Admin> getAll() { return query(null, null); }

    @Override
    public Admin getById(long id) {
        ArrayList<Admin> l = query("id=?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    private ContentValues toValues(Admin a) {
        ContentValues v = new ContentValues();
        v.put("username", a.getUsername());
        v.put("password", a.getPassword());
        v.put("full_name", a.getName());
        v.put("email", a.getEmail());
        v.put("phone", a.getPhone());
        v.put("dob", a.getDob());
        return v;
    }

    private ArrayList<Admin> query(String where, String[] args) {
        ArrayList<Admin> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_ADMIN, null, where, args, null, null, null);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }
}

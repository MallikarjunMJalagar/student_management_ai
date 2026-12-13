package com.example.studentmanagementsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers who is logged in (SharedPreferences). Used for login and logout. */
public class SessionManager {
    private static final String PREF = "sms_session";
    private static final String KEY_ADMIN_ID = "admin_id";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }
    public void login(long adminId)  { prefs.edit().putLong(KEY_ADMIN_ID, adminId).apply(); }
    public void logout()             { prefs.edit().clear().apply(); }
    public boolean isLoggedIn()      { return prefs.getLong(KEY_ADMIN_ID, -1) != -1; }
    public long getAdminId()         { return prefs.getLong(KEY_ADMIN_ID, -1); }
}

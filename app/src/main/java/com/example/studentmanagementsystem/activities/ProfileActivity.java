package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.AdminDAO;
import com.example.studentmanagementsystem.models.Admin;
import com.example.studentmanagementsystem.models.Person;
import com.example.studentmanagementsystem.utils.SessionManager;

/** Admin profile, app information and logout. */
public class ProfileActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setHeader("Admin Profile", false);
        setupBottomNav(R.id.nav_profile);

        Admin admin = new AdminDAO(this).getById(new SessionManager(this).getAdminId());
        if (admin != null) {
            Person p = admin;    // polymorphism: Admin handled as a Person
            bindPerson(p, (TextView) findViewById(R.id.tv_avatar), (TextView) findViewById(R.id.tv_name),
                    (TextView) findViewById(R.id.tv_role), (TextView) findViewById(R.id.tv_info));
            ((TextView) findViewById(R.id.tv_details)).setText("Username: " + admin.getUsername() + "\nEmail: " + admin.getEmail()
                    + "\nPhone: " + admin.getPhone() + "\nDate of birth: " + admin.getDob());
        }
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            new SessionManager(this).logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }
}

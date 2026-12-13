package com.example.studentmanagementsystem.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.models.Person;
import com.example.studentmanagementsystem.utils.DateUtils;
import com.example.studentmanagementsystem.utils.SessionManager;
import com.example.studentmanagementsystem.utils.Validator;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;

/** Parent of all screens after login: shared header, bottom navigation, toast and date picker. */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new SessionManager(this).isLoggedIn()) {      // not logged in -> back to login
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        }
    }

    protected void setHeader(String title, boolean showBack) {
        TextView t = findViewById(R.id.tv_header_title);
        t.setText(title);
        View back = findViewById(R.id.btn_back);
        if (showBack) {
            back.setVisibility(View.VISIBLE);
            back.setOnClickListener(v -> finish());
        }
    }

    /** Bottom navigation shared by the 5 main screens. */
    protected void setupBottomNav(final int selectedId) {
        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            Class<?> target;
            if (id == R.id.nav_home) target = MainActivity.class;
            else if (id == R.id.nav_students) target = StudentListActivity.class;
            else if (id == R.id.nav_academics) target = AcademicsActivity.class;
            else if (id == R.id.nav_reports) target = ReportsActivity.class;
            else target = ProfileActivity.class;
            startActivity(new Intent(this, target));
            overridePendingTransition(0, 0);
            finish();
            return true;
        });
    }

    protected void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }

    /** Opens a date picker and writes yyyy-MM-dd into the given TextView/Button. */
    protected void pickDate(final TextView target) {
        Calendar c = Calendar.getInstance();
        String current = target.getText().toString();
        if (Validator.isValidDate(current)) {
            String[] p = current.split("-");
            c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        }
        new DatePickerDialog(this, (view, y, m, d) -> target.setText(DateUtils.format(y, m, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /**
     * RUNTIME POLYMORPHISM: the parameter type is Person, but at runtime it can be a Student or an Admin.
     * getRole() and getDisplayInfo() run the version belonging to the real object.
     */
    protected void bindPerson(Person p, TextView avatar, TextView name, TextView role, TextView info) {
        avatar.setText(p.getAvatarText());
        name.setText(p.getName());
        role.setText(p.getRole());
        info.setText(p.getDisplayInfo());
    }
}

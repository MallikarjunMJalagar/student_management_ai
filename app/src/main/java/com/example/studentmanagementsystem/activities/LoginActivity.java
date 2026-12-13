package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.database.AdminDAO;
import com.example.studentmanagementsystem.models.Admin;
import com.example.studentmanagementsystem.utils.SessionManager;
import com.example.studentmanagementsystem.utils.Validator;

/** Admin login. Demo account: admin / admin123 */
public class LoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        Button btn = findViewById(R.id.btn_login);
        btn.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String user = etUsername.getText().toString();
        String pass = etPassword.getText().toString();
        if (Validator.isEmpty(user)) { etUsername.setError("Enter username"); return; }
        if (Validator.isEmpty(pass)) { etPassword.setError("Enter password"); return; }
        try {
            Admin admin = new AdminDAO(this).login(user, pass);
            if (admin == null) {
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                return;
            }
            new SessionManager(this).login(admin.getId());
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Login error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}

package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.utils.SessionManager;

/** Shows the logo for 1.8 seconds, then opens Dashboard (if logged in) or Login. */
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean in = new SessionManager(this).isLoggedIn();
            startActivity(new Intent(this, in ? MainActivity.class : LoginActivity.class));
            finish();
        }, 1800);
    }
}

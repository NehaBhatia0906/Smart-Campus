package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AcademicsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_academics);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        // Setup Buttons (Semester logic placeholder)
        Button btnSem1 = findViewById(R.id.btnSem1);
        Button btnSem2 = findViewById(R.id.btnSem2);

        btnSem1.setOnClickListener(v -> Toast.makeText(this, "Semester 1 Loaded", Toast.LENGTH_SHORT).show());
        btnSem2.setOnClickListener(v -> Toast.makeText(this, "Semester 2 Loaded", Toast.LENGTH_SHORT).show());

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navAcademics = findViewById(R.id.nav_academics);
        LinearLayout navFaculty = findViewById(R.id.nav_faculty);
        LinearLayout navProfile = findViewById(R.id.nav_profile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(0, 0);
        });

        // Current Page is Academics - No Action needed for navAcademics

        navFaculty.setOnClickListener(v -> {
            startActivity(new Intent(this, FacultyActivity.class));
            overridePendingTransition(0, 0);
        });

        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(0, 0);
        });
    }
}
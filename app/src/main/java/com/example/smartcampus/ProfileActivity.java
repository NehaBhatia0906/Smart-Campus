package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private boolean isIdVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Hide the default Action Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Handle "Show Digital ID" button click
        Button btnShowId = findViewById(R.id.btn_show_id);
        btnShowId.setOnClickListener(v -> {
            isIdVisible = !isIdVisible;
            if (isIdVisible) {
                btnShowId.setText("Hide Digital ID");
                Toast.makeText(ProfileActivity.this, "Digital ID Displayed (Simulated)", Toast.LENGTH_SHORT).show();
                // In a real app, you would set a View to View.VISIBLE here
            } else {
                btnShowId.setText("Show Digital ID");
            }
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        // Find the navigation items
        LinearLayout navHome = findViewById(R.id.nav_home);
        LinearLayout navAcademics = findViewById(R.id.nav_academics);
        LinearLayout navFaculty = findViewById(R.id.nav_faculty);
        LinearLayout navProfile = findViewById(R.id.nav_profile);

        // Set Click Listeners
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        navAcademics.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, AcademicsActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        navFaculty.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, FacultyActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        // Current Page is Profile - No action needed for navProfile
    }
}
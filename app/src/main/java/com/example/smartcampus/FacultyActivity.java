package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class FacultyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty);

        // Hide the default Action Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize simple interaction for the "Book Office Hour" button
        // Note: In a real app, this would open a dialog or new screen
        Button bookButton = findViewById(R.id.book_button_id); // You might need to add an ID to the button in XML if you haven't
        if (bookButton != null) {
            bookButton.setOnClickListener(v ->
                    Toast.makeText(FacultyActivity.this, "Booking request sent to Dr. Rajesh!", Toast.LENGTH_SHORT).show()
            );
        }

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
            Intent intent = new Intent(FacultyActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0); // Disable animation for smooth tab switching
        });

        navAcademics.setOnClickListener(v -> {
            Intent intent = new Intent(FacultyActivity.this, AcademicsActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        // Current Page is Faculty - No action needed for navFaculty

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(FacultyActivity.this, ProfileActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }
}
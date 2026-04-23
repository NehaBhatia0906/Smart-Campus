package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddAnnouncementActivity extends AppCompatActivity {

    private EditText announcementInput;
    private Button publishButton;
    private Button viewIssuesButton;
    private Button logoutButton; // Added for Logout
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_announcement);

        // 1. Link UI Elements
        announcementInput = findViewById(R.id.et_announcement);
        publishButton = findViewById(R.id.btn_publish);
        viewIssuesButton = findViewById(R.id.btn_view_issues);
        logoutButton = findViewById(R.id.btn_logout_admin); // Link the logout button

        // Point Firebase to our "live_updates" node
        databaseReference = FirebaseDatabase.getInstance().getReference("live_updates");

        // 2. Logic for publishing announcements (WITH 2 MINUTE DEMO DELAY)
        publishButton.setOnClickListener(v -> {
            String message = announcementInput.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(this, "Please write an announcement first!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show a warning toast
            Toast.makeText(this, "Publishing in 2 minutes! Switch to Student account.", Toast.LENGTH_LONG).show();
            announcementInput.setText(""); // Clear the box

            // Delay the actual Firebase upload by 2 minutes (120,000 milliseconds)
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                databaseReference.push().setValue(message).addOnCompleteListener(task -> {
                    // Silent upload in the background
                });
            }, 120000);
        }); // <-- Properly closed the button logic here!

        // 3. Logic to open the live tickets dashboard
        if (viewIssuesButton != null) {
            viewIssuesButton.setOnClickListener(v -> {
                Intent intent = new Intent(AddAnnouncementActivity.this, AdminIssuesActivity.class);
                startActivity(intent);
            });
        }

        // 4. SECURE LOGOUT LOGIC
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> {
                // Tell Firebase to kill the session
                FirebaseAuth.getInstance().signOut();

                // Route back to Login screen
                Intent intent = new Intent(AddAnnouncementActivity.this, LoginActivity.class);

                // FLAG_ACTIVITY_CLEAR_TASK wipes the history so the back button won't bypass the login screen
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

                Toast.makeText(this, "Admin Logged Out", Toast.LENGTH_SHORT).show();
                finish(); // Destroy this activity completely
            });
        }
    }
}
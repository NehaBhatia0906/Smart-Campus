package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private RadioButton rbAdmin; // Added for the new toggle
    private FirebaseAuth mAuth;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        rbAdmin = findViewById(R.id.rb_admin); // Link the Admin radio button

        btnLogin.setOnClickListener(v -> loginUser());

        // 🚨 DISABLED FOR PRODUCTION: University apps do not allow open registration
        tvRegister.setOnClickListener(v -> {
            Toast.makeText(this, "Registration closed. Contact IT Department.", Toast.LENGTH_SHORT).show();
        });
    }

    private void loginUser() {
        // Force lowercase to prevent case-sensitive typos during demo
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();
        boolean isAdmin = rbAdmin.isChecked(); // Check if Admin toggle is selected

        // 1. Validation Logic Based on Role
        if (isAdmin) {
            // Admin Demo Validation
            if (!password.equals("admin123")) {
                etPassword.setError("Invalid Admin Password. (Use: admin123)");
                etPassword.requestFocus();
                return;
            }
        } else {
            // Student Demo Validation
            String collegeEmailPattern = "^[a-z]+\\.[a-z]+\\.\\d{4}@smartcampus\\.edu\\.in$";
            if (!email.matches(collegeEmailPattern)) {
                etEmail.setError("Format: firstname.lastname.year@smartcampus.edu.in");
                etEmail.requestFocus();
                return;
            }
            if (!password.equals("STUDENT")) {
                etPassword.setError("Invalid. University portal password required.");
                etPassword.requestFocus();
                return;
            }
        }

        Toast.makeText(this, "Verifying credentials...", Toast.LENGTH_SHORT).show();

        // 2. Authenticate with Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Save to Shared Preferences
                        sessionManager.createLoginSession(email);
                        Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                        // 3. 🚨 Route based on Role 🚨
                        if (isAdmin) {
                            startActivity(new Intent(LoginActivity.this, AddAnnouncementActivity.class));
                        } else {
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        }
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Account not found in University Database.", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
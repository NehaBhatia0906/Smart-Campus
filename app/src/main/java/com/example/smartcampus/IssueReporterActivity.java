package com.example.smartcampus;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;

public class IssueReporterActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private ImageView ivPhoto;
    private EditText etDesc;
    private Bitmap capturedImageBitmap = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_reporter);

        ivPhoto = findViewById(R.id.iv_issue_photo);
        etDesc = findViewById(R.id.et_issue_desc);
        Button btnCapture = findViewById(R.id.btn_capture_photo);
        Button btnSubmit = findViewById(R.id.btn_submit_issue);

        btnCapture.setOnClickListener(v -> dispatchTakePictureIntent());
        btnSubmit.setOnClickListener(v -> submitReport());
    }

    // FIX 1: Bypassing the Android 11 Visibility rules with a try-catch
    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Error: No camera app found on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            if (extras != null) {
                capturedImageBitmap = (Bitmap) extras.get("data");
                ivPhoto.setImageBitmap(capturedImageBitmap);
                ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }
    }

    private void submitReport() {
        String description = etDesc.getText().toString().trim();

        if (capturedImageBitmap == null) {
            Toast.makeText(this, "Please capture a photo of the issue.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (description.isEmpty()) {
            etDesc.setError("Please describe the issue and room number");
            return;
        }

        Toast.makeText(this, "Uploading report...", Toast.LENGTH_SHORT).show();

        // FIX 2: Convert the image to a Base64 Text String for the Free Plan
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Compress quality to 50% to ensure the string doesn't get too large for the database
        capturedImageBitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
        byte[] imageBytes = baos.toByteArray();
        String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

        // FIX 3: Structure the Data for Admin Tracking
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String studentUid = (currentUser != null) ? currentUser.getUid() : "Unknown_User";

        DatabaseReference issuesRef = FirebaseDatabase.getInstance().getReference("facility_issues").push();

        HashMap<String, Object> issueData = new HashMap<>();
        issueData.put("description", description);
        issueData.put("status", "Pending"); // The admin can change this in Firebase
        issueData.put("timestamp", ServerValue.TIMESTAMP);
        issueData.put("reported_by_uid", studentUid);
        issueData.put("image_data_base64", base64Image); // Saves the image as text!

        issuesRef.setValue(issueData).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Issue reported to Administration!", Toast.LENGTH_LONG).show();
            finish(); // Go back to Home
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to submit. Check internet.", Toast.LENGTH_SHORT).show();
        });
    }
}
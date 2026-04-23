package com.example.smartcampus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MarkAttendanceActivity extends AppCompatActivity {

    private TextView tvStatus;
    private FusedLocationProviderClient fusedLocationClient;

    // 📍 Define your classroom's EXACT coordinates here
    // Currently set to Mumbai (approximate) - change these to test!
    private final double CLASSROOM_LAT = 19.0760;
    private final double CLASSROOM_LNG = 72.8777;

    // The maximum allowed distance to mark attendance (in meters)
    private final float ALLOWED_RADIUS = 50.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        tvStatus = findViewById(R.id.tv_attendance_status);
        Button btnScan = findViewById(R.id.btn_scan_attendance);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnScan.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            } else {
                tvStatus.setText("Scanning location...");
                tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                verifyLocation();
            }
        });
    }

    private void verifyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, studentLocation -> {
            if (studentLocation != null) {

                // 1. Create a Location object for the classroom
                Location classroomLocation = new Location("");
                classroomLocation.setLatitude(CLASSROOM_LAT);
                classroomLocation.setLongitude(CLASSROOM_LNG);

                // 2. Calculate the distance in meters
                double distanceInMeters = GeofenceUtils.calculateDistanceInMeters(
                        studentLocation.getLatitude(),
                        studentLocation.getLongitude(),
                        CLASSROOM_LAT,
                        CLASSROOM_LNG
                );

                // 3. Make the decision!
                if (distanceInMeters <= ALLOWED_RADIUS) {
                    tvStatus.setText("✅ SUCCESS: You are " + (int)distanceInMeters + "m away. Attendance Marked!");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                    // TODO: Here is where you would push "Present" to Firebase!

                } else {
                    tvStatus.setText("❌ FAILED: You are " + (int)distanceInMeters + "m away. Get closer to the lab!");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }

            } else {
                tvStatus.setText("Error: Could not get GPS. Turn on location.");
                Toast.makeText(this, "Please open Google Maps once to calibrate GPS", Toast.LENGTH_LONG).show();
            }
        });
    }
}
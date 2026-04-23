package com.example.smartcampus;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CourseDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Find the TextView in the XML
        TextView titleText = findViewById(R.id.course_title);

        // Catch the data passed via Intent from the HomeFragment
        String incomingCourse = getIntent().getStringExtra("COURSE_NAME");
        if (incomingCourse != null) {
            titleText.setText(incomingCourse);
        }
    }
}
package com.example.smartcampus;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TimetableActivity extends AppCompatActivity {

    private RecyclerView rvTimetable;
    private TimetableAdapter adapter;
    private List<TimetableModel> classList;
    private Spinner spinnerDays;
    private TextView tvBatchIndicator;
    private String userBatch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        tvBatchIndicator = findViewById(R.id.tv_batch_indicator);
        spinnerDays = findViewById(R.id.spinner_days);
        rvTimetable = findViewById(R.id.rv_timetable);

        rvTimetable.setLayoutManager(new LinearLayoutManager(this));
        classList = new ArrayList<>();
        adapter = new TimetableAdapter(classList);
        rvTimetable.setAdapter(adapter);

        setupSpinner();
        fetchUserBatch();
    }

    private void setupSpinner() {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, days);
        spinnerDays.setAdapter(spinnerAdapter);

        spinnerDays.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!userBatch.isEmpty()) {
                    String selectedDay = days[position].toLowerCase();
                    loadTimetableFromFirebase(selectedDay);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchUserBatch() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        DatabaseReference profileRef = FirebaseDatabase.getInstance().getReference("profiles").child(currentUser.getUid());
        profileRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userBatch = snapshot.child("batch").getValue(String.class);
                if (userBatch != null) {
                    tvBatchIndicator.setText("Showing Schedule for Batch " + userBatch);
                    // Load Monday by default once batch is found
                    loadTimetableFromFirebase("monday");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TimetableActivity.this, "Failed to load batch", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTimetableFromFirebase(String day) {
        DatabaseReference timetableRef = FirebaseDatabase.getInstance().getReference("timetable").child("batch_" + userBatch).child(day);

        timetableRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                classList.clear();
                for (DataSnapshot classSnap : snapshot.getChildren()) {
                    TimetableModel model = classSnap.getValue(TimetableModel.class);
                    if (model != null) {
                        classList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Timetable", "Database error", error.toException());
            }
        });
    }
}
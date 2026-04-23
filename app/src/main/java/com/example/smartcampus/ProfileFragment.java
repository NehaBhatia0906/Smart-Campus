package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileFragment extends Fragment {

    private TextView tvInitial, tvName, tvRoll, tvDept;
    private Button btnLogout;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // 1. Link UI Elements
        tvInitial = view.findViewById(R.id.tv_profile_initial);
        tvName = view.findViewById(R.id.tv_profile_name);
        tvRoll = view.findViewById(R.id.tv_profile_roll);
        tvDept = view.findViewById(R.id.tv_profile_dept);
        btnLogout = view.findViewById(R.id.btn_logout);

        mAuth = FirebaseAuth.getInstance();

        // 2. Fetch Data
        fetchUserProfile();

        // 3. Setup Logout Logic
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(getActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Send user back to LoginActivity and clear the backstack
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });


        return view;
    }

    private void fetchUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        DatabaseReference profileRef = FirebaseDatabase.getInstance().getReference("profiles").child(currentUser.getUid());

        profileRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String roll = snapshot.child("roll_number").getValue(String.class);
                    String batch = snapshot.child("batch").getValue(String.class);
                    String dept = snapshot.child("department").getValue(String.class);

                    if (name != null && !name.isEmpty()) {
                        tvName.setText(name);
                        tvInitial.setText(String.valueOf(name.charAt(0)).toUpperCase()); // Grabs the first letter
                    }
                    if (roll != null && batch != null) {
                        tvRoll.setText("Roll No: " + roll + " | Batch " + batch);
                    }
                    if (dept != null) {
                        tvDept.setText(dept);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Profile", "Failed to fetch profile", error.toException());
            }
        });
    }
}
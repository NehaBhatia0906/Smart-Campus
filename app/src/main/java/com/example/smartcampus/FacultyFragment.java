package com.example.smartcampus;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

public class FacultyFragment extends Fragment {

    private RecyclerView rvFaculty;
    private FacultyAdapter adapter;
    private List<FacultyModel> facultyList;
    private String currentStudentName = "Student";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Ensure fragment_faculty.xml contains a RecyclerView with ID rv_faculty_list!
        View view = inflater.inflate(R.layout.fragment_faculty, container, false);

        rvFaculty = view.findViewById(R.id.rv_faculty_list);
        rvFaculty.setLayoutManager(new LinearLayoutManager(getContext()));

        facultyList = new ArrayList<>();

        fetchStudentNameAndFaculty();

        return view;
    }

    private void fetchStudentNameAndFaculty() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        // 1. Get the Student's real name for the tickets
        DatabaseReference profileRef = FirebaseDatabase.getInstance().getReference("profiles").child(currentUser.getUid());
        profileRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.hasChild("name")) {
                    currentStudentName = snapshot.child("name").getValue(String.class);
                }

                // 2. Now fetch the Faculty
                fetchFacultyData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                fetchFacultyData(); // Fetch anyway if name fails
            }
        });
    }

    private void fetchFacultyData() {
        DatabaseReference facultyRef = FirebaseDatabase.getInstance().getReference("faculty");
        facultyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                facultyList.clear();
                for (DataSnapshot facSnap : snapshot.getChildren()) {
                    FacultyModel model = facSnap.getValue(FacultyModel.class);
                    if (model != null) {
                        model.id = facSnap.getKey(); // Assign the firebase key (e.g., fac_nupurg)

                        // Default to true if the node doesn't exist yet so your demo works!
                        if (!facSnap.hasChild("is_in_cabin")) {
                            model.is_in_cabin = true;
                        }

                        facultyList.add(model);
                    }
                }

                adapter = new FacultyAdapter(getContext(), facultyList, currentStudentName);
                rvFaculty.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Faculty", "Failed to fetch faculty", error.toException());
            }
        });
    }
}
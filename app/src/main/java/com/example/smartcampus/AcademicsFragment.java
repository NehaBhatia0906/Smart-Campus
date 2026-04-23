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

public class AcademicsFragment extends Fragment {

    private RecyclerView rvAcademics;
    private AcademicsAdapter adapter;
    private List<SemesterResultModel> resultList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_academics, container, false);

        rvAcademics = view.findViewById(R.id.rv_academics_list);
        rvAcademics.setLayoutManager(new LinearLayoutManager(getContext()));

        resultList = new ArrayList<>();
        adapter = new AcademicsAdapter(resultList);
        rvAcademics.setAdapter(adapter);

        fetchSemesterResults();

        return view;
    }

    private void fetchSemesterResults() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        DatabaseReference resultsRef = FirebaseDatabase.getInstance().getReference("profiles")
                .child(currentUser.getUid()).child("results");

        resultsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                resultList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    String semesterName = snap.getKey();
                    String sgpa = String.valueOf(snap.child("sgpa").getValue());
                    String cgpa = String.valueOf(snap.child("cgpa").getValue());
                    String percentage = String.valueOf(snap.child("percentage").getValue()); // New fetch

                    if (semesterName != null && !sgpa.equals("null")) {
                        // Passes 4 parameters instead of 3
                        resultList.add(new SemesterResultModel(semesterName, sgpa, cgpa, percentage));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Academics", "Failed to fetch results", error.toException());
            }
        });
    }
}
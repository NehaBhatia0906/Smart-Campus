package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    // Dynamic UI Elements (Top Section)
    private TextView tvGreetingName;
    private TextView tvCurrentSubject;
    private TextView tvCurrentTimeRoom;
    private TextView tvHappeningNowLabel;

    // Announcements
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private List<String> masterAnnouncementsList;

    // Attendance RecyclerView
    private RecyclerView rvAttendance;
    private AttendanceAdapter attendanceAdapter;
    private List<SubjectModel> subjectList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. Link Dynamic UI Elements
        tvGreetingName = view.findViewById(R.id.tv_greeting_name);
        tvCurrentSubject = view.findViewById(R.id.tv_current_subject);
        tvCurrentTimeRoom = view.findViewById(R.id.tv_current_time_room);
        tvHappeningNowLabel = view.findViewById(R.id.tv_happening_now_label);

        // 2. Setup Announcements List
        listView = view.findViewById(R.id.announcements_list);
        masterAnnouncementsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, masterAnnouncementsList);
        listView.setAdapter(adapter);

        // 3. Setup Buttons
        Button btnViewCourse = view.findViewById(R.id.btn_view_course);
        btnViewCourse.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), TimetableActivity.class);
            startActivity(intent);
        });

        // 🚨 ADDED BACK: The Report Issue button listener (without GPS)
        Button btnReportIssue = view.findViewById(R.id.btn_report_issue);
        if (btnReportIssue != null) {
            btnReportIssue.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), IssueReporterActivity.class);
                startActivity(intent);
            });
        }

        // 4. Setup Attendance Horizontal List
        rvAttendance = view.findViewById(R.id.rv_attendance);
        if (rvAttendance != null) {
            rvAttendance.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
            subjectList = new ArrayList<>();
            attendanceAdapter = new AttendanceAdapter(subjectList);
            rvAttendance.setAdapter(attendanceAdapter);
        }

        // 5. Fetch Data
        fetchLiveFirebaseUpdates();
        //fetchMockRestApiNotices();
        fetchUserData();

        return view;
    }

    // ==========================================
    // THE 48-HOUR FLEX LOGIC
    // ==========================================

    // Extracts the hidden creation time, heavily safeguarded against manual database entries
    private long getTimestampFromPushId(String pushId) {
        // 🚨 THE FIX: If the key is too short, gracefully ignore it instead of crashing
        if (pushId == null || pushId.length() < 8) {
            return 0;
        }

        try {
            String PUSH_CHARS = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz";
            long time = 0;
            for (int i = 0; i < 8; i++) {
                int charIndex = PUSH_CHARS.indexOf(pushId.charAt(i));
                if (charIndex == -1) return 0; // Safety catch for weird characters
                time = time * 64 + charIndex;
            }
            return time;
        } catch (Exception e) {
            return 0; // Ultimate fallback: If the math fails, just treat it as an old post
        }
    }

    private boolean containsSpecificDate(String text) {
        String lower = text.toLowerCase();
        if (lower.matches(".*\\b(jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)\\b.*")) return true;
        if (lower.matches(".*\\b\\d{1,2}(st|nd|rd|th)\\b.*")) return true;
        if (lower.matches(".*\\b\\d{1,2}/\\d{1,2}\\b.*")) return true;
        return false;
    }

    private void fetchLiveFirebaseUpdates() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("live_updates");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Clear the list completely every time we get an update
                masterAnnouncementsList.clear();

                long currentTime = System.currentTimeMillis();
                long fortyEightHoursInMillis = 48L * 60 * 60 * 1000;

                for (DataSnapshot data : snapshot.getChildren()) {
                    String pushKey = data.getKey();
                    String updateMessage = data.getValue(String.class);

                    if (pushKey != null && updateMessage != null) {
                        long postTime = getTimestampFromPushId(pushKey);
                        boolean isOld = (currentTime - postTime) > fortyEightHoursInMillis;
                        boolean hasDate = containsSpecificDate(updateMessage);

                        if (!isOld || hasDate) {
                            masterAnnouncementsList.add(0, updateMessage);
                        }
                    }
                }

                // 🚨 THE EMPTY STATE FIX 🚨
                if (masterAnnouncementsList.isEmpty()) {
                    masterAnnouncementsList.add("No announcements for the day");
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // ==========================================
    // USER DATA & TIMETABLE LOGIC
    // ==========================================

    private void fetchUserData() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String currentUid = currentUser.getUid();
        DatabaseReference profileRef = FirebaseDatabase.getInstance().getReference("profiles").child(currentUid);

        profileRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class);
                if (name != null) tvGreetingName.setText("Hello, " + name + "!");

                String batch = snapshot.child("batch").getValue(String.class);
                if (batch != null) fetchCurrentClass("batch_" + batch);

                subjectList.clear();
                DataSnapshot subjectsSnap = snapshot.child("subjects");
                for (DataSnapshot subjectSnap : subjectsSnap.getChildren()) {
                    String subjectName = subjectSnap.getKey();
                    Integer theoryAttended = subjectSnap.child("theory_attended").getValue(Integer.class);
                    Integer theoryTotal = subjectSnap.child("theory_total").getValue(Integer.class);
                    Integer labAttended = subjectSnap.child("lab_attended").getValue(Integer.class);
                    Integer labTotal = subjectSnap.child("lab_total").getValue(Integer.class);

                    if (theoryTotal != null && theoryTotal > 0) {
                        subjectList.add(new SubjectModel(subjectName, theoryAttended != null ? theoryAttended : 0, theoryTotal));
                    }
                    if (labTotal != null && labTotal > 0) {
                        subjectList.add(new SubjectModel(subjectName + " Lab", labAttended != null ? labAttended : 0, labTotal));
                    }
                }
                if (attendanceAdapter != null) attendanceAdapter.notifyDataSetChanged();

                // 🚨 THE EMPTY SPACE FIX: Hide the attendance container if there are no subjects
                if (getView() != null) {
                    View attendanceContainer = getView().findViewById(R.id.rv_attendance);
                    if (subjectList.isEmpty() && attendanceContainer != null) {
                        attendanceContainer.setVisibility(View.GONE);
                    } else if (attendanceContainer != null) {
                        attendanceContainer.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Failed to load user data", error.toException());
            }
        });
    }

    private void fetchCurrentClass(String batchNode) {
        TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
        Calendar calendar = Calendar.getInstance(istTimeZone);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        String dayString = "";

        switch (dayOfWeek) {
            case Calendar.MONDAY: dayString = "monday"; break;
            case Calendar.TUESDAY: dayString = "tuesday"; break;
            case Calendar.WEDNESDAY: dayString = "wednesday"; break;
            case Calendar.THURSDAY: dayString = "thursday"; break;
            case Calendar.FRIDAY: dayString = "friday"; break;
            default: dayString = "weekend"; break;
        }

        if (dayString.equals("weekend")) {
            tvCurrentSubject.setText("No Classes Today");
            tvCurrentTimeRoom.setText("Enjoy your weekend!");
            return;
        }

        DatabaseReference timetableRef = FirebaseDatabase.getInstance().getReference("timetable").child(batchNode).child(dayString);
        timetableRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    tvCurrentSubject.setText("Free Day");
                    tvCurrentTimeRoom.setText("No classes scheduled");
                    return;
                }

                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                timeFormat.setTimeZone(istTimeZone);
                String currentTimeString = timeFormat.format(new Date());
                boolean classFound = false;

                for (DataSnapshot classSnap : snapshot.getChildren()) {
                    String timeRange = classSnap.child("time").getValue(String.class);
                    if (timeRange != null && timeRange.contains("-")) {
                        String startTime = timeRange.split("-")[0].trim();
                        String endTime = timeRange.split("-")[1].trim();

                        if (currentTimeString.compareTo(startTime) >= 0 && currentTimeString.compareTo(endTime) <= 0) {
                            String subject = classSnap.child("subject").getValue(String.class);
                            String room = classSnap.child("room").getValue(String.class);
                            String type = classSnap.child("type").getValue(String.class);

                            tvHappeningNowLabel.setText("HAPPENING NOW");
                            tvCurrentSubject.setText(subject + " " + type);
                            tvCurrentTimeRoom.setText(timeRange + " | Room: " + room);
                            classFound = true;
                            break;
                        }
                    }
                }

                if (!classFound) {
                    tvHappeningNowLabel.setText("STATUS");
                    tvCurrentSubject.setText("Free Period");
                    tvCurrentTimeRoom.setText("No active classes right now");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchMockRestApiNotices() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);
        apiService.getCampusNotices().enqueue(new Callback<List<Notice>>() {
            @Override
            public void onResponse(Call<List<Notice>> call, Response<List<Notice>> response) {
                if (!response.isSuccessful()) return;
                List<Notice> notices = response.body();
                if (notices != null) {
                    for (int i = 0; i < 10 && i < notices.size(); i++) {
                        masterAnnouncementsList.add("📌 " + notices.get(i).getTitle());
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<Notice>> call, Throwable t) {}
        });
    }
}
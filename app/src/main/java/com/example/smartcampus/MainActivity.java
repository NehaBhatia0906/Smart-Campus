package com.example.smartcampus;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {

    private ScaleGestureDetector scaleDetector;
    private GestureDetectorCompat tapAndScrollDetector;
    private FrameLayout fragmentContainer;
    private float scaleFactor = 1.0f;
    private SwipeRefreshLayout swipeRefresh;

    // Add this variable right at the top of your MainActivity class, above onCreate:
    private long appStartTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Record exactly when the app opened so we don't get spammed with old announcements
        appStartTime = System.currentTimeMillis();

        fragmentContainer = findViewById(R.id.fragment_container);
        swipeRefresh = findViewById(R.id.global_swipe_refresh);

        // --- Bottom Navigation Setup ---
        setupNavigation();

        // Load Default Fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            updateNavHighlight(findViewById(R.id.nav_home));
        }

        // ==========================================
        // REAL-TIME ANNOUNCEMENT NOTIFICATIONS
        // ==========================================

        // 1. Ask Android 13+ for Notification Permission
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        // 2. Setup the Notification System and Listen to Firebase
        createNotificationChannel();
        listenForNewAnnouncements();

        // ==========================================
        // PULL TO REFRESH LOGIC
        // ==========================================
        swipeRefresh.setOnRefreshListener(() -> {
            android.widget.Toast.makeText(this, "Refreshing...", android.widget.Toast.LENGTH_SHORT).show();
            swipeRefresh.postDelayed(() -> swipeRefresh.setRefreshing(false), 1500);
        });

        swipeRefresh.setOnChildScrollUpCallback((parent, child) -> {
            if (fragmentContainer.getChildCount() > 0) {
                View fragmentView = fragmentContainer.getChildAt(0);
                return canViewScrollUp(fragmentView);
            }
            return false;
        });

        // --- Gestures ---
        setupGestures();
    }

    // ==========================================
    // FIREBASE NOTIFICATION LOGIC
    // ==========================================

    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    "campus_announcements",
                    "Campus Announcements",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Live updates from the Admin");
            android.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void listenForNewAnnouncements() {
        com.google.firebase.database.DatabaseReference ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("live_updates");

        ref.addChildEventListener(new com.google.firebase.database.ChildEventListener() {
            @Override
            public void onChildAdded(@androidx.annotation.NonNull com.google.firebase.database.DataSnapshot snapshot, @androidx.annotation.Nullable String previousChildName) {
                String message = snapshot.getValue(String.class);
                String pushKey = snapshot.getKey();

                if (pushKey != null && message != null) {
                    long postTime = getTimestampFromPushId(pushKey);

                    // Only trigger notification if the announcement was posted AFTER the app was opened
                    if (postTime > appStartTime) {
                        sendAnnouncementNotification(message);
                    }
                }
            }
            @Override public void onChildChanged(@androidx.annotation.NonNull com.google.firebase.database.DataSnapshot snapshot, @androidx.annotation.Nullable String previousChildName) {}
            @Override public void onChildRemoved(@androidx.annotation.NonNull com.google.firebase.database.DataSnapshot snapshot) {}
            @Override public void onChildMoved(@androidx.annotation.NonNull com.google.firebase.database.DataSnapshot snapshot, @androidx.annotation.Nullable String previousChildName) {}
            @Override public void onCancelled(@androidx.annotation.NonNull com.google.firebase.database.DatabaseError error) {}
        });
    }

    private void sendAnnouncementNotification(String message) {
        android.content.Intent intent = new android.content.Intent(this, MainActivity.class);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(this, 0, intent, android.app.PendingIntent.FLAG_IMMUTABLE);

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, "campus_announcements")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("New Campus Announcement 🚨")
                .setContentText(message)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        android.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build()); // Unique ID per notification
        }
    }

    private long getTimestampFromPushId(String pushId) {
        if (pushId == null || pushId.length() < 8) return 0;
        try {
            String PUSH_CHARS = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz";
            long time = 0;
            for (int i = 0; i < 8; i++) {
                int charIndex = PUSH_CHARS.indexOf(pushId.charAt(i));
                if (charIndex == -1) return 0;
                time = time * 64 + charIndex;
            }
            return time;
        } catch (Exception e) {
            return 0;
        }
    }
    private boolean canViewScrollUp(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (view.canScrollVertically(-1)) return true;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (canViewScrollUp(group.getChildAt(i))) return true;
            }
        }
        return view.canScrollVertically(-1);
    }

    // ==========================================
    // FIX: HIGHLIGHTING CUSTOM NAVIGATION BAR
    // ==========================================
    private void setupNavigation() {
        View navHome = findViewById(R.id.nav_home);
        View navAcad = findViewById(R.id.nav_academics);
        View navFac = findViewById(R.id.nav_faculty);
        View navProf = findViewById(R.id.nav_profile);

        if (navHome != null) navHome.setOnClickListener(v -> {
            loadFragment(new HomeFragment());
            updateNavHighlight(navHome);
        });

        if (navAcad != null) navAcad.setOnClickListener(v -> {
            loadFragment(new AcademicsFragment());
            updateNavHighlight(navAcad);
        });

        if (navFac != null) navFac.setOnClickListener(v -> {
            loadFragment(new FacultyFragment());
            updateNavHighlight(navFac);
        });

        if (navProf != null) navProf.setOnClickListener(v -> {
            loadFragment(new ProfileFragment());
            updateNavHighlight(navProf);
        });
    }

    // Helper method to visually dim inactive tabs and highlight the active one
    private void updateNavHighlight(View activeView) {
        int[] navIds = {R.id.nav_home, R.id.nav_academics, R.id.nav_faculty, R.id.nav_profile};
        for (int id : navIds) {
            View view = findViewById(id);
            if (view != null) {
                if (view == activeView) {
                    view.setAlpha(1.0f); // Fully opaque and highlighted
                } else {
                    view.setAlpha(0.4f); // Dimmed out when inactive
                }
            }
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void setupGestures() {
        scaleDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                scaleFactor *= detector.getScaleFactor();
                scaleFactor = Math.max(0.8f, Math.min(scaleFactor, 2.0f));
                fragmentContainer.setScaleX(scaleFactor);
                fragmentContainer.setScaleY(scaleFactor);
                return true;
            }
        });

        tapAndScrollDetector = new GestureDetectorCompat(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                scaleFactor = 1.0f;
                fragmentContainer.setScaleX(1.0f);
                fragmentContainer.setScaleY(1.0f);
                return true;
            }
        });
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getPointerCount() == 3 && ev.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) {
            Toast.makeText(this, "GLOBAL SOS!", Toast.LENGTH_SHORT).show();
        }
        scaleDetector.onTouchEvent(ev);
        tapAndScrollDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }
}
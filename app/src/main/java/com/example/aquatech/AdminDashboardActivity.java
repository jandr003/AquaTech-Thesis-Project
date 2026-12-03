package com.example.aquatech;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvCompletedCount, tvInProgressCount, tvSubmissionCount, tvOverdueCount, tvAdminName, tvGreeting;
    private DatabaseReference dbRef;
    private FirebaseAuth mAuth;

    private static final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        mAuth = FirebaseAuth.getInstance();

        setupStatusBar();
        initializeViews();
        setAdminIdentity();
        setupFirebase();
    }

    private void initializeViews() {
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);
        tvSubmissionCount = findViewById(R.id.tvSubmissionCount);
        tvOverdueCount = findViewById(R.id.tvOverdueCount);

        tvAdminName = findViewById(R.id.tvAdminName);
        tvGreeting = findViewById(R.id.tvGreeting);
        updateGreetingText();

        View notifIcon = findViewById(R.id.notificationIcon);
        if (notifIcon != null) {
            notifIcon.setOnClickListener(v -> Log.d("ADMIN_DASHBOARD", "Notification icon clicked"));
        }

        View cardOpen = findViewById(R.id.cardOpen);
        if (cardOpen != null) {
            cardOpen.setOnClickListener(v -> {
                startActivity(new Intent(this, OpenRequestsActivity.class));
            });
        }

        View cardInProgress = findViewById(R.id.cardInProgress);
        if (cardInProgress != null) {
            cardInProgress.setOnClickListener(v -> {
                startActivity(new Intent(this, TrackTechniciansActivity.class));
            });
        }

        View cardSubmissions = findViewById(R.id.cardSubmissions);
        if (cardSubmissions != null) {
            cardSubmissions.setOnClickListener(v -> {
                startActivity(new Intent(this, SubmissionsActivity.class));
            });
        }

        View cardCompleted = findViewById(R.id.cardCompleted);
        if (cardCompleted != null) {
            cardCompleted.setOnClickListener(v -> {
                startActivity(new Intent(this, CompletedRequestsActivity.class));
            });
        }

        View cardTechPerf = findViewById(R.id.cardActionTechPerf);
        if (cardTechPerf != null) {
            cardTechPerf.setOnClickListener(v -> {
                startActivity(new Intent(this, TechnicianPerformanceListActivity.class));
            });
        }

        View cardLogs = findViewById(R.id.cardActionLogs);
        if (cardLogs != null) {
            cardLogs.setOnClickListener(v -> {
                startActivity(new Intent(this, AdminLogsActivity.class));
            });
        }

        View navHome = findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(v -> {
                View sv = findViewById(R.id.dashboardScrollView);
                if (sv != null) {
                    sv.scrollTo(0, 0);
                }
            });
        }

        View navTechs = findViewById(R.id.navTechs);
        if (navTechs != null) {
            navTechs.setOnClickListener(v -> startActivity(new Intent(this, ManageTechniciansActivity.class)));
        }

        View navHistory = findViewById(R.id.navHistory);
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(this, AdminServiceHistoryActivity.class)));
        }

        View navProfile = findViewById(R.id.navProfile);
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> startActivity(new Intent(this, AdminProfileActivity.class)));
        }
    }

    private void setupFirebase() {
        dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests");
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                int completed = 0;
                int inProgress = 0;
                int openCount = 0;
                int submission = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String status = ds.child("status").getValue(String.class);
                    String assignedTechName = ds.child("assignedTechName").getValue(String.class);

                    if (status != null) {
                        String s = status.trim().toLowerCase();
                        if (s.equals("completed")) {
                            completed++;
                        } else if (s.equals("submission") || s.equals("submitted")) {
                            submission++;
                        } else if (s.equals("in progress") || s.equals("ongoing") || s.equals("arrived")) {
                            inProgress++;
                        } else if (s.equals("open") || s.equals("assigned")) {
                            if (assignedTechName != null && !assignedTechName.isEmpty()) {
                                inProgress++;
                            } else {
                                openCount++;
                            }
                        }
                    }
                }

                if (tvCompletedCount != null) {
                    tvCompletedCount.setText(String.valueOf(completed));
                }

                if (tvInProgressCount != null) {
                    tvInProgressCount.setText(String.valueOf(inProgress));
                }

                if (tvOverdueCount != null) {
                    tvOverdueCount.setText(String.valueOf(openCount));
                }

                if (tvSubmissionCount != null) {
                    tvSubmissionCount.setText(String.valueOf(submission));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public static void addAdminLog(String message) {
        try {
            DatabaseReference logRef = FirebaseDatabase.getInstance(DB_URL).getReference("AdminLogs").push();
            Map<String, Object> log = new HashMap<>();
            log.put("message", message);
            log.put("timestamp", ServerValue.TIMESTAMP);
            logRef.setValue(log);
        } catch (Exception e) {
            Log.e("LOG_ERROR", "Failed to add log: " + e.getMessage());
        }
    }

    private String getAdminEmail() {
        if (getIntent() != null && getIntent().hasExtra("USER_EMAIL")) {
            String emailExtra = getIntent().getStringExtra("USER_EMAIL");
            if (emailExtra != null) {
                return emailExtra.toLowerCase().trim();
            }
        }
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            return user.getEmail().toLowerCase().trim();
        }
        return "";
    }

    private void setAdminIdentity() {
        String email = getAdminEmail();
        if (tvAdminName != null) {
            tvAdminName.setText(getDisplayNameByEmail(email));
        }
    }

    private String getDisplayNameByEmail(String email) {
        if (email != null && (email.equals("management@aquasmartguard.ph") || email.equals("admin@aquasmartguard.ph"))) {
            return "Administrator";
        }
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            return user.getDisplayName();
        }
        return "Administrator";
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }

    private void updateGreetingText() {
        if (tvGreeting == null) {
            return;
        }

        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            tvGreeting.setText("Good morning,");
        } else if (timeOfDay >= 12 && timeOfDay < 16) {
            tvGreeting.setText("Good afternoon,");
        } else {
            tvGreeting.setText("Good evening,");
        }
    }
}

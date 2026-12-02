package com.example.aquatech;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationHistoryAdapter adapter;
    private List<NotificationModel> notificationList;
    private final List<NotificationModel> masterNotificationList = new ArrayList<>();
    private DatabaseReference dbRef;
    private FirebaseAuth mAuth;

    private TextView chipAll, chipNew;
    private int currentFilterMode = 0;

    private static final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void attachBaseContext(Context newBase) {
        Context langContext = LanguageHelper.applyLanguage(newBase);
        super.attachBaseContext(FontSizeHelper.applyFontSize(langContext != null ? langContext : newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        setupStatusBar();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.notificationsRecyclerView);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            notificationList = new ArrayList<>();
            adapter = new NotificationHistoryAdapter(this, notificationList);
            recyclerView.setAdapter(adapter);
        }

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        setupFilterChips();

        if (mAuth.getCurrentUser() != null) {
            dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("CustomerNotifications")
                    .child(mAuth.getCurrentUser().getUid());
            loadNotifications();
        }
    }

    private void setupFilterChips() {
        chipAll = findViewById(R.id.chipAllNotif);
        chipNew = findViewById(R.id.chipNewNotif);

        if (chipAll != null) {
            chipAll.setOnClickListener(v -> {
                currentFilterMode = 0;
                updateFilterChipUi();
                filterNotifications();
            });
        }

        if (chipNew != null) {
            chipNew.setOnClickListener(v -> {
                currentFilterMode = 1;
                updateFilterChipUi();
                filterNotifications();
            });
        }
    }

    private void updateFilterChipUi() {
        if (chipAll != null) {
            if (currentFilterMode == 0) {
                chipAll.setBackgroundResource(R.drawable.bg_solid_blue_pill);
                chipAll.setTextColor(Color.WHITE);
                chipAll.setTypeface(null, Typeface.BOLD);
            } else {
                chipAll.setBackgroundResource(R.drawable.bg_filter_chip);
                chipAll.setTextColor(Color.parseColor("#64748B"));
                chipAll.setTypeface(null, Typeface.NORMAL);
            }
        }

        if (chipNew != null) {
            if (currentFilterMode == 1) {
                chipNew.setBackgroundResource(R.drawable.bg_solid_blue_pill);
                chipNew.setTextColor(Color.WHITE);
                chipNew.setTypeface(null, Typeface.BOLD);
            } else {
                chipNew.setBackgroundResource(R.drawable.bg_filter_chip);
                chipNew.setTextColor(Color.parseColor("#64748B"));
                chipNew.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private void filterNotifications() {
        if (notificationList == null) {
            return;
        }

        notificationList.clear();
        if (currentFilterMode == 1) {
            for (NotificationModel n : masterNotificationList) {
                if (!n.isRead()) {
                    notificationList.add(n);
                }
            }
        } else {
            notificationList.addAll(masterNotificationList);
        }

        TextView tvEmpty = findViewById(R.id.tvEmptyNotifications);
        if (tvEmpty != null) {
            if (notificationList.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.GONE);
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }

    private void loadNotifications() {
        if (dbRef == null) {
            return;
        }

        TextView tvBadge = findViewById(R.id.tvNotifCountBadge);

        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                masterNotificationList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    NotificationModel model = ds.getValue(NotificationModel.class);
                    if (model != null) {
                        masterNotificationList.add(model);
                    }
                }
                Collections.sort(masterNotificationList, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));

                int count = masterNotificationList.size();
                if (tvBadge != null) {
                    tvBadge.setText(count + " Alerts");
                }

                filterNotifications();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(NotificationActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static void addNotification(String userId, String message, String type, String ticketId) {
        if (userId == null) {
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance(DB_URL).getReference("CustomerNotifications").child(userId);
        String id = ref.push().getKey();
        if (id != null) {
            NotificationModel notification = new NotificationModel(id, message, System.currentTimeMillis(), type, ticketId);
            ref.child(id).setValue(notification);
        }
    }
}

package com.example.aquatech;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TechnicianDetailActivity extends AppCompatActivity {

    private ImageView ivTechDetailAvatar, ivTechCert;
    private TextView tvTechDetailName, tvTechDetailRole, tvTechDetailExperience, tvTechDetailRating, tvTechDetailJobs, tvTechDetailPhone, tvTechDetailStatus;
    private RecyclerView rvSharedMedia;
    private TextView tvEmptySharedMedia;
    private SharedMediaAdapter sharedMediaAdapter;
    private final List<ChatMessage> allMessagesList = new ArrayList<>();
    private List<ChatMessage> sharedMediaList;
    private int currentMediaTab = 1;
    private DatabaseReference dbRef;
    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_detail);

        setupStatusBar();
        initializeViews();
        loadTechnicianData();
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }

    private void initializeViews() {
        View btnBack = findViewById(R.id.btnBackTechDetail);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        ivTechDetailAvatar = findViewById(R.id.ivTechDetailAvatar);
        ivTechCert = findViewById(R.id.ivTechCert);

        tvTechDetailName = findViewById(R.id.tvTechDetailName);
        tvTechDetailRole = findViewById(R.id.tvTechDetailRole);
        tvTechDetailExperience = findViewById(R.id.tvTechDetailExperience);
        tvTechDetailRating = findViewById(R.id.tvTechDetailRating);
        tvTechDetailJobs = findViewById(R.id.tvTechDetailJobs);
        tvTechDetailPhone = findViewById(R.id.tvTechDetailPhone);
        tvTechDetailStatus = findViewById(R.id.tvTechDetailStatus);

        String intentName = getIntent().getStringExtra("TECH_NAME");
        if (intentName != null && !intentName.isEmpty()) {
            if (tvTechDetailName != null) {
                tvTechDetailName.setText(intentName);
            }
        }

        View btnReport = findViewById(R.id.btnReportTech);
        if (btnReport != null) {
            btnReport.setOnClickListener(v -> {
                showReportTechDialog();
            });
        }
    }

    private void loadTechnicianData() {
        String techId = getIntent().getStringExtra("TECH_ID");
        if (techId == null || techId.isEmpty()) {
            return;
        }

        dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(techId);
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (snapshot.exists()) {
                    String name = snapshot.child("fullName").getValue(String.class);
                    if (name == null || name.isEmpty()) {
                        name = snapshot.child("name").getValue(String.class);
                    }

                    if (name != null && !name.isEmpty() && tvTechDetailName != null) {
                        tvTechDetailName.setText(name);
                    }

                    String phone = snapshot.child("phone").getValue(String.class);
                    if (phone == null || phone.isEmpty()) {
                        phone = snapshot.child("phoneNumber").getValue(String.class);
                    }

                    if (phone != null && !phone.isEmpty() && tvTechDetailPhone != null) {
                        tvTechDetailPhone.setText(phone);
                    }

                    String experience = snapshot.child("experienceYears").getValue(String.class);
                    if (experience == null || experience.isEmpty()) {
                        experience = snapshot.child("experience").getValue(String.class);
                    }

                    if (tvTechDetailExperience != null) {
                        if (experience != null && !experience.isEmpty()) {
                            tvTechDetailExperience.setText(getString(R.string.tech_experience_format, experience));
                        } else {
                            tvTechDetailExperience.setText(getString(R.string.tech_experience_fallback));
                        }
                    }

                    String role = snapshot.child("role").getValue(String.class);
                    if (tvTechDetailRole != null && role != null && !role.isEmpty()) {
                        tvTechDetailRole.setText(role);
                    }

                    Double ratingVal = snapshot.child("rating").getValue(Double.class);
                    if (tvTechDetailRating != null) {
                        if (ratingVal != null && ratingVal > 0) {
                            tvTechDetailRating.setText(getString(R.string.tech_rating_format, ratingVal));
                        } else {
                            tvTechDetailRating.setText(getString(R.string.tech_rating_fallback));
                        }
                    }

                    Long jobsCount = snapshot.child("completedJobs").getValue(Long.class);
                    if (tvTechDetailJobs != null) {
                        if (jobsCount != null && jobsCount > 0) {
                            tvTechDetailJobs.setText(getString(R.string.tech_jobs_format, jobsCount));
                        } else {
                            tvTechDetailJobs.setText(getString(R.string.tech_jobs_fallback));
                        }
                    }

                    int[] techAvatars = {
                            R.drawable.technician_avatar1,
                            R.drawable.technician_avatar2,
                            R.drawable.technician_avatar3,
                            R.drawable.technician_avatar4,
                            R.drawable.technician_avatar5,
                            R.drawable.technician_avatar6,
                            R.drawable.technician_avatar7,
                            R.drawable.technician_avatar8
                    };
                    int defaultAvatar = techAvatars[Math.abs(techId.hashCode()) % techAvatars.length];

                    String avatarUrl = snapshot.child("profileImageUrl").getValue(String.class);
                    if (avatarUrl != null && !avatarUrl.isEmpty() && ivTechDetailAvatar != null) {
                        Glide.with(TechnicianDetailActivity.this).load(avatarUrl).placeholder(defaultAvatar).into(ivTechDetailAvatar);
                    } else if (ivTechDetailAvatar != null) {
                        ivTechDetailAvatar.setImageResource(defaultAvatar);
                    }

                    String certUrl = snapshot.child("verification").child("certUrl").getValue(String.class);
                    if (certUrl != null && !certUrl.isEmpty() && ivTechCert != null) {
                        Glide.with(TechnicianDetailActivity.this).load(certUrl).into(ivTechCert);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        setupSharedMedia();
    }

    private void setupSharedMedia() {
        rvSharedMedia = findViewById(R.id.rvSharedMedia);
        tvEmptySharedMedia = findViewById(R.id.tvEmptySharedMedia);

        View btnViewMore = findViewById(R.id.btnViewMoreTechMedia);
        if (btnViewMore != null) {
            btnViewMore.setOnClickListener(v -> openFullSharedMediaGallery());
        }

        TextView chipMedia = findViewById(R.id.chipTechMedia);
        TextView chipFiles = findViewById(R.id.chipTechFiles);
        TextView chipLinks = findViewById(R.id.chipTechLinks);

        if (chipMedia != null) {
            chipMedia.setOnClickListener(v -> selectMediaTab(1, chipMedia, chipFiles, chipLinks));
        }
        if (chipFiles != null) {
            chipFiles.setOnClickListener(v -> selectMediaTab(2, chipMedia, chipFiles, chipLinks));
        }
        if (chipLinks != null) {
            chipLinks.setOnClickListener(v -> selectMediaTab(3, chipMedia, chipFiles, chipLinks));
        }

        if (rvSharedMedia != null) {
            sharedMediaList = new ArrayList<>();
            sharedMediaAdapter = new SharedMediaAdapter(sharedMediaList);
            rvSharedMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvSharedMedia.setAdapter(sharedMediaAdapter);

            loadSharedMediaData();
        }
    }

    private void openFullSharedMediaGallery() {
        String techId = getIntent().getStringExtra("TECH_ID");
        String myUid = FirebaseAuth.getInstance().getUid();
        if (techId == null || myUid == null) {
            return;
        }

        String chatId1 = techId + "_" + myUid;
        String chatId2 = myUid + "_" + techId;

        DatabaseReference chatRef1 = FirebaseDatabase.getInstance(DB_URL).getReference("UserChats").child(chatId1);
        chatRef1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String targetChatId = snapshot.exists() ? chatId1 : chatId2;
                Intent intent = new Intent(TechnicianDetailActivity.this, GroupSharedMediaActivity.class);
                intent.putExtra("CHAT_ID", targetChatId);
                startActivity(intent);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Intent intent = new Intent(TechnicianDetailActivity.this, GroupSharedMediaActivity.class);
                intent.putExtra("CHAT_ID", chatId1);
                startActivity(intent);
            }
        });
    }

    private void selectMediaTab(int tab, TextView chipMedia, TextView chipFiles, TextView chipLinks) {
        currentMediaTab = tab;
        int activeTextColor = Color.parseColor("#2196F3");
        int inactiveTextColor = Color.parseColor("#64748B");

        if (chipMedia != null) {
            chipMedia.setTextColor(tab == 1 ? activeTextColor : inactiveTextColor);
        }
        if (chipFiles != null) {
            chipFiles.setTextColor(tab == 2 ? activeTextColor : inactiveTextColor);
        }
        if (chipLinks != null) {
            chipLinks.setTextColor(tab == 3 ? activeTextColor : inactiveTextColor);
        }

        filterAndDisplayMedia();
    }

    private void filterAndDisplayMedia() {
        if (sharedMediaList == null) {
            return;
        }

        sharedMediaList.clear();
        for (ChatMessage msg : allMessagesList) {
            if (msg == null) {
                continue;
            }

            String name = msg.getFileName();
            boolean isPdf = name != null && name.toLowerCase(Locale.ROOT).endsWith(".pdf");
            String uriStr = msg.getFileUri();
            if (uriStr == null || uriStr.isEmpty()) {
                uriStr = msg.getFileUrl();
            }
            boolean hasMedia = uriStr != null && !uriStr.isEmpty();
            String text = msg.getText();
            boolean isLink = text != null && text.toLowerCase(Locale.ROOT).contains("http");

            if (currentMediaTab == 1 && (hasMedia || !isPdf) && !isLink) {
                if (hasMedia && !isPdf) {
                    sharedMediaList.add(msg);
                }
            } else if (currentMediaTab == 2 && isPdf) {
                sharedMediaList.add(msg);
            } else if (currentMediaTab == 3 && isLink) {
                sharedMediaList.add(msg);
            }
        }

        boolean hasItems = !sharedMediaList.isEmpty();

        if (tvEmptySharedMedia != null) {
            tvEmptySharedMedia.setVisibility(hasItems ? View.GONE : View.VISIBLE);
        }

        if (rvSharedMedia != null) {
            rvSharedMedia.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        }

        if (sharedMediaAdapter != null) {
            sharedMediaAdapter.notifyDataSetChanged();
        }
    }

    private void loadSharedMediaData() {
        String techId = getIntent().getStringExtra("TECH_ID");
        String myUid = FirebaseAuth.getInstance().getUid();
        if (techId == null || myUid == null) {
            return;
        }

        String chatId1 = techId + "_" + myUid;
        String chatId2 = myUid + "_" + techId;

        DatabaseReference chatRef = FirebaseDatabase.getInstance(DB_URL).getReference("UserChats").child(chatId1).child("messages");

        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allMessagesList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ChatMessage msg = ds.getValue(ChatMessage.class);
                    if (msg != null) {
                        allMessagesList.add(msg);
                    }
                }

                if (allMessagesList.isEmpty()) {
                    DatabaseReference chatRef2 = FirebaseDatabase.getInstance(DB_URL).getReference("UserChats").child(chatId2).child("messages");
                    chatRef2.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snap2) {
                            if (snap2.exists()) {
                                for (DataSnapshot ds2 : snap2.getChildren()) {
                                    ChatMessage msg2 = ds2.getValue(ChatMessage.class);
                                    if (msg2 != null) {
                                        allMessagesList.add(msg2);
                                    }
                                }
                            }
                            filterAndDisplayMedia();
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            filterAndDisplayMedia();
                        }
                    });
                } else {
                    filterAndDisplayMedia();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void showReportTechDialog() {
        String techId = getIntent().getStringExtra("TECH_ID");
        String techName = getIntent().getStringExtra("TECH_NAME");

        Dialog d = new Dialog(this);
        d.setContentView(R.layout.dialog_report_technician);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        View btnClose = d.findViewById(R.id.btnCloseReportDialog);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                d.dismiss();
            });
        }

        View btnSubmit = d.findViewById(R.id.btnSubmitReport);
        RadioGroup rgReasons = d.findViewById(R.id.rgReportReasons);
        EditText etComments = d.findViewById(R.id.etReportComments);

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                String reason = getString(R.string.report_reason_rude);
                if (rgReasons != null) {
                    int checkedId = rgReasons.getCheckedRadioButtonId();
                    if (checkedId == R.id.rbReason2) {
                        reason = getString(R.string.report_reason_late);
                    } else if (checkedId == R.id.rbReason3) {
                        reason = getString(R.string.report_reason_poor);
                    } else if (checkedId == R.id.rbReason4) {
                        reason = getString(R.string.report_reason_pricing);
                    } else if (checkedId == R.id.rbReason5) {
                        reason = getString(R.string.report_reason_safety);
                    }
                }

                String comments = etComments != null ? etComments.getText().toString().trim() : "";
                if (!comments.isEmpty()) {
                    reason += " (" + comments + ")";
                }

                submitTechnicianReport(techId, techName, reason);
                d.dismiss();
            });
        }

        d.show();
    }

    private void submitTechnicianReport(String techId, String techName, String reason) {
        String myUid = FirebaseAuth.getInstance().getUid();
        if (myUid == null) {
            return;
        }

        DatabaseReference reportsRef = FirebaseDatabase.getInstance(DB_URL).getReference("TechnicianReports").push();
        Map<String, Object> reportData = new HashMap<>();
        reportData.put("reportId", reportsRef.getKey());
        reportData.put("techId", techId != null ? techId : "Unknown");
        reportData.put("techName", techName != null ? techName : "Technician");
        reportData.put("reportedByUserId", myUid);
        reportData.put("reason", reason);
        reportData.put("timestamp", System.currentTimeMillis());

        reportsRef.setValue(reportData);

        DatabaseReference adminLogsRef = FirebaseDatabase.getInstance(DB_URL).getReference("AdminLogs").push();
        AdminLogModel logModel = new AdminLogModel(
                "Technician Reported: " + (techName != null ? techName : "Technician") + " - " + reason,
                System.currentTimeMillis()
        );

        adminLogsRef.setValue(logModel).addOnSuccessListener(aVoid -> {
            Toast.makeText(TechnicianDetailActivity.this, getString(R.string.report_submitted_toast), Toast.LENGTH_LONG).show();
        });
    }
}

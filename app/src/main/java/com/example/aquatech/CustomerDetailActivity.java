package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CustomerDetailActivity extends AppCompatActivity {

    private ImageView ivCustAvatar;
    private TextView tvCustName, tvCustPhone, tvCustAddress, tvCustTicketId, tvCustUnit, tvCustSchedule;
    private RecyclerView rvSharedMedia;
    private TextView tvEmptySharedMedia;
    private CustomerSharedMediaAdapter sharedMediaAdapter;
    private final List<ChatMessage> allMessagesList = new ArrayList<>();
    private List<ChatMessage> sharedMediaList;
    private int currentMediaTab = 1;
    private String customerId, techId;
    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void attachBaseContext(Context newBase) {
        Context langContext = LanguageHelper.applyLanguage(newBase);
        super.attachBaseContext(FontSizeHelper.applyFontSize(langContext != null ? langContext : newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_detail);

        customerId = getIntent().getStringExtra("CUSTOMER_ID");
        techId = getIntent().getStringExtra("TECH_ID");

        setupStatusBar();
        initializeViews();
        loadCustomerProfileData();
        loadActiveTicketData();
        setupSharedMedia();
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
        View btnBack = findViewById(R.id.btnBackCustDetail);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        ivCustAvatar = findViewById(R.id.ivCustDetailAvatar);
        tvCustName = findViewById(R.id.tvCustDetailName);
        tvCustPhone = findViewById(R.id.tvCustDetailPhone);
        tvCustAddress = findViewById(R.id.tvCustDetailAddress);
        tvCustTicketId = findViewById(R.id.tvCustDetailTicketId);
        tvCustUnit = findViewById(R.id.tvCustDetailUnit);
        tvCustSchedule = findViewById(R.id.tvCustDetailSchedule);

        String intentName = getIntent().getStringExtra("CUSTOMER_NAME");
        if (intentName != null && !intentName.isEmpty()) {
            if (tvCustName != null) {
                tvCustName.setText(intentName);
            }
        }
    }

    private void loadCustomerProfileData() {
        if (customerId == null || customerId.isEmpty()) {
            return;
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(customerId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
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

                    if (name != null && !name.isEmpty() && tvCustName != null) {
                        tvCustName.setText(name);
                    }

                    String phone = snapshot.child("phone").getValue(String.class);
                    if (phone == null || phone.isEmpty()) {
                        phone = snapshot.child("phoneNumber").getValue(String.class);
                    }

                    if (phone != null && !phone.isEmpty() && tvCustPhone != null) {
                        tvCustPhone.setText(phone);
                    }

                    String address = snapshot.child("address").getValue(String.class);
                    if (address != null && !address.isEmpty() && tvCustAddress != null) {
                        tvCustAddress.setText(address);
                    }

                    int defaultAvatar = getCustomerAvatarDrawable(customerId);
                    String avatarUrl = snapshot.child("profileImageUrl").getValue(String.class);

                    if (avatarUrl != null && !avatarUrl.isEmpty() && ivCustAvatar != null) {
                        Glide.with(CustomerDetailActivity.this).load(avatarUrl).placeholder(defaultAvatar).into(ivCustAvatar);
                    } else if (ivCustAvatar != null) {
                        ivCustAvatar.setImageResource(defaultAvatar);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void loadActiveTicketData() {
        if (customerId == null || customerId.isEmpty()) {
            return;
        }

        DatabaseReference reqRef = FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests");
        Query query = reqRef.orderByChild("userId").equalTo(customerId).limitToLast(1);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        String refNo = ds.child("referenceNo").getValue(String.class);
                        if (refNo == null || refNo.isEmpty()) {
                            refNo = ds.getKey();
                        }

                        SharedPreferences prefs = getSharedPreferences("AquaTechPrefs", MODE_PRIVATE);
                        boolean showTicket = prefs.getBoolean("display_show_ticket", true);

                        if (refNo != null && tvCustTicketId != null) {
                            String cleanRef = refNo.startsWith("SRO-") ? refNo.substring(4) : refNo;
                            tvCustTicketId.setText(cleanRef);
                            tvCustTicketId.setVisibility(showTicket ? View.VISIBLE : View.GONE);
                        }

                        String unitModel = ds.child("unitModel").getValue(String.class);
                        if (unitModel != null && !unitModel.isEmpty() && tvCustUnit != null) {
                            tvCustUnit.setText(unitModel);
                        }

                        String date = ds.child("date").getValue(String.class);
                        String timeRange = ds.child("timeRange").getValue(String.class);

                        if (tvCustSchedule != null) {
                            String displaySched = (date != null ? date : "") + (timeRange != null ? " | " + timeRange : "");
                            tvCustSchedule.setText(displaySched.isEmpty() ? getString(R.string.scheduled_appointment_fallback) : displaySched);
                        }

                        String reqAddress = ds.child("address").getValue(String.class);
                        if (reqAddress != null && !reqAddress.isEmpty() && tvCustAddress != null) {
                            tvCustAddress.setText(reqAddress);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void setupSharedMedia() {
        rvSharedMedia = findViewById(R.id.rvCustSharedMedia);
        tvEmptySharedMedia = findViewById(R.id.tvEmptyCustSharedMedia);

        View btnViewMore = findViewById(R.id.btnViewMoreCustMedia);
        if (btnViewMore != null) {
            btnViewMore.setOnClickListener(v -> openFullSharedMediaGallery());
        }

        TextView chipMedia = findViewById(R.id.chipCustMedia);
        TextView chipFiles = findViewById(R.id.chipCustFiles);
        TextView chipLinks = findViewById(R.id.chipCustLinks);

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
            sharedMediaAdapter = new CustomerSharedMediaAdapter(sharedMediaList);
            rvSharedMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvSharedMedia.setAdapter(sharedMediaAdapter);

            loadSharedMediaData();
        }
    }

    private void openFullSharedMediaGallery() {
        String myUid = FirebaseAuth.getInstance().getUid();
        if (myUid == null || customerId == null) {
            return;
        }

        String chatId1 = myUid + "_" + customerId;
        String chatId2 = customerId + "_" + myUid;

        DatabaseReference chatRef1 = FirebaseDatabase.getInstance(DB_URL).getReference("UserChats").child(chatId1);
        chatRef1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String targetChatId = snapshot.exists() ? chatId1 : chatId2;
                Intent intent = new Intent(CustomerDetailActivity.this, GroupSharedMediaActivity.class);
                intent.putExtra("CHAT_ID", targetChatId);
                startActivity(intent);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Intent intent = new Intent(CustomerDetailActivity.this, GroupSharedMediaActivity.class);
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
        String myUid = FirebaseAuth.getInstance().getUid();
        if (customerId == null || myUid == null) {
            return;
        }

        String chatId1 = myUid + "_" + customerId;
        String chatId2 = customerId + "_" + myUid;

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

    private int getCustomerAvatarDrawable(String custId) {
        if (custId != null) {
            int hash = Math.abs(custId.hashCode()) % 8;
            switch (hash) {
                case 1:
                    return R.drawable.customer_avatar2;
                case 2:
                    return R.drawable.customer_avatar3;
                case 3:
                    return R.drawable.customer_avatar4;
                case 4:
                    return R.drawable.customer_avatar5;
                case 5:
                    return R.drawable.customer_avatar6;
                case 6:
                    return R.drawable.customer_avatar7;
                case 7:
                    return R.drawable.customer_avatar8;
                default:
                    return R.drawable.customer_avatar1;
            }
        }
        return R.drawable.customer_avatar1;
    }
}

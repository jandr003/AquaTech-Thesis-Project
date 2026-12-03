package com.example.aquatech;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ViewSubmissionReportActivity extends AppCompatActivity {

    private ImageView ivProof;
    private TextView tvTicketID, tvTechName, tvCustomerName, tvAddress, tvServiceType, tvRemarks;
    private String ticketId;
    private DatabaseReference dbRef;
    private static final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void attachBaseContext(Context newBase) {
        Context langContext = LanguageHelper.applyLanguage(newBase);
        super.attachBaseContext(FontSizeHelper.applyFontSize(langContext != null ? langContext : newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_submission_report);

        setupStatusBar();
        initializeViews();

        ticketId = getIntent().getStringExtra("TICKET_ID");
        if (ticketId == null) {
            Toast.makeText(this, "Ticket ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests");
        loadSubmissionReport();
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
        View btnBack = findViewById(R.id.btnBackViewReport);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ivProof = findViewById(R.id.ivProofViewReport);
        tvTicketID = findViewById(R.id.tvTicketIDViewReport);
        tvTechName = findViewById(R.id.tvTechNameViewReport);
        tvCustomerName = findViewById(R.id.tvCustomerNameViewReport);
        tvAddress = findViewById(R.id.tvAddressViewReport);
        tvServiceType = findViewById(R.id.tvServiceTypeViewReport);
        tvRemarks = findViewById(R.id.tvRemarksViewReport);

        View btnApprove = findViewById(R.id.btnApproveViewReport);
        if (btnApprove != null) {
            btnApprove.setOnClickListener(v -> approveReport());
        }

        View btnRevision = findViewById(R.id.btnRevisionViewReport);
        if (btnRevision != null) {
            btnRevision.setOnClickListener(v -> requestRevision());
        }
    }

    private void loadSubmissionReport() {
        if (dbRef == null || ticketId == null) {
            return;
        }

        dbRef.orderByChild("ticketId").equalTo(ticketId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        String tId = ds.child("ticketId").getValue(String.class);
                        if (tId == null) {
                            tId = ds.getKey();
                        }

                        if (tvTicketID != null) {
                            tvTicketID.setText("#" + (tId != null ? tId : ticketId));
                        }

                        String tech = ds.child("assignedTechName").getValue(String.class);
                        if (tvTechName != null) {
                            tvTechName.setText(tech != null ? tech : "Technician");
                        }

                        String customer = ds.child("customerName").getValue(String.class);
                        if (tvCustomerName != null) {
                            tvCustomerName.setText(customer != null ? customer : "Customer");
                        }

                        String address = ds.child("address").getValue(String.class);
                        if (tvAddress != null) {
                            tvAddress.setText(address != null ? address : "Address N/A");
                        }

                        String remarks = ds.child("technicianRemarks").getValue(String.class);
                        if (tvRemarks != null) {
                            tvRemarks.setText(remarks != null && !remarks.isEmpty() ? remarks : "No technician remarks provided.");
                        }

                        String proofUrl = ds.child("proofImageUrl").getValue(String.class);
                        if (proofUrl != null && !proofUrl.isEmpty() && ivProof != null) {
                            Glide.with(ViewSubmissionReportActivity.this)
                                    .load(proofUrl)
                                    .placeholder(R.drawable.img_place_holder)
                                    .centerCrop()
                                    .into(ivProof);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void approveReport() {
        if (dbRef == null || ticketId == null) {
            return;
        }

        dbRef.orderByChild("ticketId").equalTo(ticketId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        ds.getRef().child("status").setValue("Completed").addOnSuccessListener(aVoid -> {
                            Toast.makeText(ViewSubmissionReportActivity.this, "Service Report Approved!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void requestRevision() {
        if (dbRef == null || ticketId == null) {
            return;
        }

        dbRef.orderByChild("ticketId").equalTo(ticketId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        ds.getRef().child("status").setValue("Resubmission Required").addOnSuccessListener(aVoid -> {
                            Toast.makeText(ViewSubmissionReportActivity.this, "Revision requested from technician", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}

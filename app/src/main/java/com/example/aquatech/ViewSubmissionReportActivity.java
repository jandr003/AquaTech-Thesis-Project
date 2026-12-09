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

import java.util.ArrayList;
import java.util.List;

public class ViewSubmissionReportActivity extends AppCompatActivity {

    private ImageView ivProof;
    private TextView tvTicketID, tvRefSro, tvTechName, tvTechPhone, tvCustomerName, tvCustomerPhone, tvAddress, tvServiceType, tvPartsUsed, tvRemarks;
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
        tvRefSro = findViewById(R.id.tvRefSroViewReport);
        tvTechName = findViewById(R.id.tvTechNameViewReport);
        tvTechPhone = findViewById(R.id.tvTechPhoneViewReport);
        tvCustomerName = findViewById(R.id.tvCustomerNameViewReport);
        tvCustomerPhone = findViewById(R.id.tvCustomerPhoneViewReport);
        tvAddress = findViewById(R.id.tvAddressViewReport);
        tvServiceType = findViewById(R.id.tvServiceTypeViewReport);
        tvPartsUsed = findViewById(R.id.tvPartsUsedViewReport);
        tvRemarks = findViewById(R.id.tvRemarksViewReport);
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
                            tvTicketID.setText(getString(R.string.ticket_id_format, (tId != null ? tId : ticketId)));
                        }

                        String refNo = ds.child("referenceNo").getValue(String.class);
                        if (tvRefSro != null) {
                            String validRef = (refNo != null && !refNo.isEmpty()) ? refNo : getString(R.string.ref_no_fallback);
                            tvRefSro.setText(getString(R.string.ref_no_format, validRef));
                        }

                        String tech = ds.child("assignedTechName").getValue(String.class);
                        if (tvTechName != null) {
                            tvTechName.setText(tech != null ? tech : getString(R.string.tech_name_fallback));
                        }

                        String techPhone = ds.child("techPhone").getValue(String.class);
                        if (tvTechPhone != null) {
                            String validPhone = (techPhone != null && !techPhone.isEmpty()) ? techPhone : getString(R.string.tech_phone_fallback);
                            tvTechPhone.setText(getString(R.string.phone_format, validPhone));
                        }

                        String customer = ds.child("customerName").getValue(String.class);
                        if (tvCustomerName != null) {
                            tvCustomerName.setText(customer != null ? customer : getString(R.string.customer_name_fallback));
                        }

                        String custPhone = ds.child("contactNumber").getValue(String.class);
                        if (custPhone == null) {
                            custPhone = ds.child("customerPhone").getValue(String.class);
                        }

                        if (tvCustomerPhone != null) {
                            String validCustPhone = (custPhone != null && !custPhone.isEmpty()) ? custPhone : getString(R.string.cust_phone_fallback);
                            tvCustomerPhone.setText(getString(R.string.phone_format, validCustPhone));
                        }

                        String address = ds.child("address").getValue(String.class);
                        if (tvAddress != null) {
                            String validAddr = (address != null ? address : getString(R.string.address_na));
                            tvAddress.setText(getString(R.string.address_format, validAddr));
                        }

                        String serviceType = getServiceTypeFromSnapshot(ds);
                        if (tvServiceType != null) {
                            tvServiceType.setText(serviceType);
                        }

                        String partsList = getPartsReplacedSummary(ds);
                        if (tvPartsUsed != null) {
                            tvPartsUsed.setText(getString(R.string.items_replaced_format, partsList));
                        }

                        String remarks = ds.child("technicianRemarks").getValue(String.class);
                        if (tvRemarks != null) {
                            tvRemarks.setText(remarks != null && !remarks.isEmpty() ? remarks : getString(R.string.no_remarks_provided));
                        }

                        String proofUrl = ds.child("proofImageUrl").getValue(String.class);
                        if (proofUrl != null && !proofUrl.isEmpty() && ivProof != null) {
                            Glide.with(ViewSubmissionReportActivity.this)
                                    .load(proofUrl)
                                    .placeholder(R.drawable.titled_design1)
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

    private String getServiceTypeFromSnapshot(DataSnapshot ds) {
        List<String> categories = new ArrayList<>();
        if (hasQty(ds, "qty_wayvalve")) {
            categories.add(getString(R.string.service_installation_kit));
        }

        if (hasQty(ds, "qty_aquatal") || hasQty(ds, "qty_uvlamp") || hasQty(ds, "qty_touchpanel") || hasQty(ds, "qty_pbcboard")) {
            categories.add(getString(R.string.service_other_parts));
        }

        if (hasQty(ds, "qty_cbc") || hasQty(ds, "qty_sediment") || hasQty(ds, "qty_inline") || hasQty(ds, "qty_smsf1") || hasQty(ds, "qty_smsf10")) {
            categories.add(getString(R.string.service_filter_preventive));
        }

        if (categories.isEmpty()) {
            return getString(R.string.service_general);
        }

        if (categories.size() == 1) {
            return categories.get(0);
        }

        if (categories.size() == 2) {
            return categories.get(0) + " & " + categories.get(1);
        }

        return categories.get(0) + ", " + categories.get(1) + " and " + categories.get(2);
    }

    private String getPartsReplacedSummary(DataSnapshot ds) {
        List<String> parts = new ArrayList<>();
        addPartIfQty(ds, "qty_sediment", "Sediment Filter", parts);
        addPartIfQty(ds, "qty_cbc", "CBC Filter", parts);
        addPartIfQty(ds, "qty_inline", "Inline Filter", parts);
        addPartIfQty(ds, "qty_wayvalve", "1/4 Way Valve", parts);
        addPartIfQty(ds, "qty_uvlamp", "UV Lamp", parts);
        addPartIfQty(ds, "qty_aquatal", "Aquatal Dispenser Unit", parts);
        addPartIfQty(ds, "qty_touchpanel", "Touch Panel Board", parts);
        addPartIfQty(ds, "qty_pbcboard", "PBC Main Board", parts);
        addPartIfQty(ds, "qty_smsf1", "SMSF-1 Filter", parts);
        addPartIfQty(ds, "qty_smsf10", "SMSF-10 Filter", parts);

        if (parts.isEmpty()) {
            return getString(R.string.no_parts_needed);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            sb.append(parts.get(i));
            if (i < parts.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private void addPartIfQty(DataSnapshot ds, String key, String name, List<String> list) {
        Object val = ds.child(key).getValue();
        if (val instanceof Number) {
            int q = ((Number) val).intValue();
            if (q > 0) {
                list.add(name + " x" + q);
            }
        }
    }

    private boolean hasQty(DataSnapshot ds, String key) {
        Object val = ds.child(key).getValue();
        return val instanceof Number && ((Number) val).intValue() > 0;
    }
}

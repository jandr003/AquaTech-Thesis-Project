package com.example.aquatech;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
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

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ServiceLogActivity extends AppCompatActivity {

    private TextView SroNumber, tvTicketReqCode, tvAquaTechnician, tvTechName, tvDateTime, tvTrackLabel;
    private RecyclerView rvOrders;
    private ImageView greaterThanIcon, btnBack, techProfileAvatar;
    private CardView mapTrackCard;

    private String assignedTechId = null;
    private String currentUid = null;
    private String currentStatus = null;
    private String currentTicketId = null;
    private boolean hasRated = false;
    private final List<OrderItem> orderList = new ArrayList<>();
    private OrderAdapter orderAdapter;

    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_log);

        currentUid = FirebaseAuth.getInstance().getUid();
        setupStatusBar();
        initializeViews();
        setupFirebaseRequestListener();
        setupListeners();
        CustomerDashboardNavHelper.setupBottomNavigation(this);
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        SroNumber = findViewById(R.id.SroNumber);
        tvTicketReqCode = findViewById(R.id.tvTicketReqCode);
        tvAquaTechnician = findViewById(R.id.tvAquaTechnician);
        tvTechName = findViewById(R.id.tvTechName);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvTrackLabel = findViewById(R.id.tvTrackLabel);
        greaterThanIcon = findViewById(R.id.greaterThanIcon);
        techProfileAvatar = findViewById(R.id.techProfileAvatar);
        mapTrackCard = findViewById(R.id.mapTrackCard);
        rvOrders = findViewById(R.id.rvOrders);

        MapView mapLog = findViewById(R.id.mapLog);
        if (mapLog != null) {
            Configuration.getInstance().setUserAgentValue(getPackageName());
            mapLog.setTileSource(TileSourceFactory.MAPNIK);
            mapLog.setMultiTouchControls(false);
            mapLog.getController().setZoom(15.0);
            GeoPoint defaultPoint = new GeoPoint(14.558472, 121.032389);
            mapLog.getController().setCenter(defaultPoint);
        }

        if (rvOrders != null) {
            rvOrders.setLayoutManager(new LinearLayoutManager(this));
            orderAdapter = new OrderAdapter(orderList);
            rvOrders.setAdapter(orderAdapter);
        }

        if (tvTechName != null) {
            tvTechName.setText(getString(R.string.dash_loading));
        }

        if (SroNumber != null) {
            SroNumber.setText(getString(R.string.fetching_sro));
        }
    }

    private void setupFirebaseRequestListener() {
        if (currentUid == null) {
            displayEmptyState();
            return;
        }

        DatabaseReference requestsRef = FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests");
        Query query = requestsRef.orderByChild("userId").equalTo(currentUid).limitToLast(1);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        displayRequestData(ds);
                    }
                } else {
                    displayEmptyState();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("SERVICE_LOG", "Error: " + error.getMessage());
                displayEmptyState();
            }
        });
    }

    private void displayEmptyState() {
        TextView tvStatusPill = findViewById(R.id.assignedTech);
        if (tvStatusPill != null) {
            tvStatusPill.setText(getString(R.string.status_no_active_request));
        }

        fetchUserReferenceNumber();

        if (tvTicketReqCode != null) {
            tvTicketReqCode.setText(getString(R.string.no_active_ticket));
        }

        if (tvAquaTechnician != null) {
            tvAquaTechnician.setText(getString(R.string.assigned_technician_label));
        }

        if (tvTechName != null) {
            tvTechName.setText(getString(R.string.no_assigned_tech));
        }

        if (tvDateTime != null) {
            tvDateTime.setText(getString(R.string.no_active_schedule));
        }

        if (tvTrackLabel != null) {
            tvTrackLabel.setText(getString(R.string.map_waiting_no_req));
        }

        if (techProfileAvatar != null) {
            techProfileAvatar.setImageResource(R.drawable.technician_avatar1);
        }

        orderList.clear();
        if (orderAdapter != null) {
            orderAdapter.notifyDataSetChanged();
        }

        if (mapTrackCard != null) {
            mapTrackCard.setAlpha(0.4f);
        }
    }

    private void fetchUserReferenceNumber() {
        if (currentUid == null) {
            if (SroNumber != null) {
                SroNumber.setText(getString(R.string.ref_no_fallback));
            }
            return;
        }

        FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(currentUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String ref = snapshot.child("referenceNo").getValue(String.class);
                        if (ref != null && !ref.isEmpty()) {
                            String formatted = ref.toUpperCase(Locale.ROOT).startsWith("SRO-") ? ref.toUpperCase(Locale.ROOT) : "SRO-" + ref;
                            if (SroNumber != null) {
                                SroNumber.setText(formatted);
                            }
                        } else if (SroNumber != null) {
                            SroNumber.setText(getString(R.string.ref_no_fallback));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (SroNumber != null) {
                            SroNumber.setText(getString(R.string.ref_no_fallback));
                        }
                    }
                });
    }

    private void displayRequestData(DataSnapshot ds) {
        if (ds == null) {
            displayEmptyState();
            return;
        }

        currentTicketId = ds.getKey();
        currentStatus = ds.child("status").getValue(String.class);
        assignedTechId = ds.child("assignedTechId").getValue(String.class);
        String assignedTechName = ds.child("assignedTechName").getValue(String.class);
        String avatarUrl = ds.child("techAvatarUrl").getValue(String.class);

        String rawSro = ds.child("referenceNo").getValue(String.class);
        if (rawSro == null) {
            rawSro = ds.child("sroNumber").getValue(String.class);
        }
        if (rawSro == null) {
            rawSro = ds.child("refNo").getValue(String.class);
        }

        if (SroNumber != null) {
            if (rawSro != null && !rawSro.isEmpty()) {
                String formattedSro = rawSro.toUpperCase(Locale.ROOT).startsWith("SRO-") ? rawSro.toUpperCase(Locale.ROOT) : "SRO-" + rawSro;
                SroNumber.setText(formattedSro);
            } else {
                fetchUserReferenceNumber();
            }
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        String ticketNumStr = currentTicketId != null ? currentTicketId : "00001";
        if (ticketNumStr.startsWith("-") || ticketNumStr.length() > 8) {
            ticketNumStr = String.format(Locale.ROOT, "%05d", Math.abs(ticketNumStr.hashCode() % 100000));
        }

        boolean isCompleted = "Completed".equalsIgnoreCase(currentStatus) ||
                "Submission".equalsIgnoreCase(currentStatus);
        boolean isCancelled = "Cancelled".equalsIgnoreCase(currentStatus) ||
                "Rejected".equalsIgnoreCase(currentStatus);
        boolean isAccepted = "In Progress".equalsIgnoreCase(currentStatus) ||
                "Accepted".equalsIgnoreCase(currentStatus);

        TextView tvStatusPill = findViewById(R.id.assignedTech);
        if (tvStatusPill != null) {
            if (isCompleted) {
                tvStatusPill.setText(getString(R.string.status_completed));
            } else if (isAccepted) {
                tvStatusPill.setText(getString(R.string.status_in_progress));
            } else if (isCancelled) {
                tvStatusPill.setText(currentStatus.toUpperCase(Locale.ROOT));
            } else {
                tvStatusPill.setText(getString(R.string.status_open));
            }
        }

        if (tvTicketReqCode != null) {
            if (isCompleted) {
                tvTicketReqCode.setText(getString(R.string.service_fulfilled));
            } else {
                tvTicketReqCode.setText(getString(R.string.ticket_req_code_format, currentYear, ticketNumStr));
            }
        }

        if (tvAquaTechnician != null) {
            if (isCompleted) {
                tvAquaTechnician.setText(getString(R.string.completed_by_label));
            } else {
                tvAquaTechnician.setText(getString(R.string.assigned_technician_label));
            }
        }

        if (tvTechName != null) {
            if (assignedTechName != null && !assignedTechName.trim().isEmpty()) {
                tvTechName.setText(assignedTechName);
            } else if (isCompleted) {
                tvTechName.setText(getString(R.string.tech_name_fallback));
            } else {
                tvTechName.setText(getString(R.string.waiting_for_technician));
            }
        }

        if (techProfileAvatar != null) {
            if (assignedTechId == null || assignedTechId.trim().isEmpty()) {
                techProfileAvatar.setImageResource(R.drawable.technician_avatar1);
            } else if (avatarUrl != null && !avatarUrl.isEmpty() && avatarUrl.startsWith("http")) {
                Glide.with(ServiceLogActivity.this)
                        .load(avatarUrl)
                        .placeholder(R.drawable.technician_avatar1)
                        .circleCrop()
                        .into(techProfileAvatar);
            } else {
                fetchTechAvatarDirectFromFirebase(assignedTechId, avatarUrl);
            }
        }

        String dateStr = ds.child("date").getValue(String.class);
        String timeRange = ds.child("timeRange").getValue(String.class);
        if (tvDateTime != null) {
            String display = (dateStr != null ? dateStr : "") + (timeRange != null ? " | " + timeRange : "");
            tvDateTime.setText(display.isEmpty() ? getString(R.string.not_scheduled) : display);
        }

        if (tvTrackLabel != null) {
            if (isCompleted) {
                tvTrackLabel.setText(getString(R.string.map_service_completed_notice));
            } else if (isAccepted && assignedTechId != null) {
                tvTrackLabel.setText(getString(R.string.tap_to_track_live));
            } else {
                tvTrackLabel.setText(getString(R.string.map_waiting_tech_accept));
            }
        }

        if (isCompleted) {
            orderList.clear();
            if (orderAdapter != null) {
                orderAdapter.notifyDataSetChanged();
            }
        } else {
            updateOrdersList(ds);
        }

        if (mapTrackCard != null) {
            boolean canTrack = isAccepted && assignedTechId != null;
            mapTrackCard.setAlpha(canTrack ? 1.0f : 0.4f);
        }

        if ("Completed".equalsIgnoreCase(currentStatus)) {
            Boolean rated = ds.child("rated").getValue(Boolean.class);
            if (rated == null || !rated) {
                showRatingDialog(currentTicketId, assignedTechName, assignedTechId);
            }
        }
    }

    private void fetchTechAvatarDirectFromFirebase(String techId, String fallbackAvatar) {
        if (techId == null || techId.isEmpty()) {
            if (techProfileAvatar != null) {
                techProfileAvatar.setImageResource(R.drawable.technician_avatar1);
            }
            return;
        }

        FirebaseDatabase.getInstance(DB_URL).getReference("Technicians").child(techId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String imgUrl = snapshot.child("profileImageUrl").getValue(String.class);
                        if (imgUrl == null) {
                            imgUrl = snapshot.child("avatar").getValue(String.class);
                        }

                        if (imgUrl != null && !imgUrl.isEmpty() && imgUrl.startsWith("http") && !isFinishing() && techProfileAvatar != null) {
                            Glide.with(ServiceLogActivity.this)
                                    .load(imgUrl)
                                    .placeholder(R.drawable.technician_avatar1)
                                    .circleCrop()
                                    .into(techProfileAvatar);
                        } else {
                            String avatarName = imgUrl != null ? imgUrl : fallbackAvatar;
                            int avatarRes = getTechAvatarDrawable(avatarName, techId);
                            if (techProfileAvatar != null) {
                                techProfileAvatar.setImageResource(avatarRes);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        int avatarRes = getTechAvatarDrawable(fallbackAvatar, techId);
                        if (techProfileAvatar != null) {
                            techProfileAvatar.setImageResource(avatarRes);
                        }
                    }
                });
    }

    private void showRatingDialog(String ticketId, String techName, String techId) {
        if (hasRated || isFinishing()) {
            return;
        }
        hasRated = true;

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_rate_technician);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.CENTER);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(android.R.style.Animation_Dialog);
        }

        ImageView ivTechProfile = dialog.findViewById(R.id.ivTechProfile);
        TextView tvName = dialog.findViewById(R.id.tvTechName);
        RatingBar ratingBar = dialog.findViewById(R.id.ratingBar);
        EditText etFeedback = dialog.findViewById(R.id.etRatingFeedback);
        Button btnSubmit = dialog.findViewById(R.id.btnSubmitRating);

        if (tvName != null) {
            tvName.setText(techName != null ? techName : "Technician");
        }

        if (techId != null) {
            FirebaseDatabase.getInstance(DB_URL).getReference("Technicians").child(techId)
                    .child("profileImageUrl").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            String url = snapshot.getValue(String.class);
                            if (url != null && !url.isEmpty() && !isFinishing() && ivTechProfile != null) {
                                Glide.with(ServiceLogActivity.this).load(url).circleCrop().into(ivTechProfile);
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                        }
                    });
        }

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                if (ratingBar == null) {
                    return;
                }

                float rating = ratingBar.getRating();
                if (rating < 1) {
                    Toast.makeText(this, "Please select at least 1 star", Toast.LENGTH_SHORT).show();
                    return;
                }

                String feedbackText = etFeedback != null && etFeedback.getText() != null ? etFeedback.getText().toString().trim() : "";

                Map<String, Object> update = new HashMap<>();
                update.put("rating", rating);
                update.put("ratingFeedback", feedbackText);
                update.put("rated", true);

                if (ticketId != null) {
                    FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests").child(ticketId)
                            .updateChildren(update).addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Thank you for your rating and feedback!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            });
                }
            });
        }

        dialog.setOnDismissListener(d -> hasRated = false);
        dialog.show();
    }

    private void updateOrdersList(DataSnapshot ds) {
        if (ds == null) {
            return;
        }

        orderList.clear();
        for (DataSnapshot child : ds.getChildren()) {
            String originalKey = child.getKey();
            if (originalKey != null) {
                String key = originalKey.toLowerCase(Locale.ROOT);
                if (key.startsWith("qty_") || key.startsWith("qty")) {
                    Object val = child.getValue();
                    int qty = 0;
                    if (val instanceof Number) {
                        qty = ((Number) val).intValue();
                    }

                    if (qty > 0) {
                        orderList.add(new OrderItem(
                                getItemNameFromKey(key),
                                getItemSubFromKey(key),
                                qty,
                                getItemImageFromKey(key)
                        ));
                    }
                }
            }
        }

        if (orderAdapter != null) {
            orderAdapter.notifyDataSetChanged();
        }
    }

    private String getItemNameFromKey(String key) {
        if (key == null) {
            return getString(R.string.part_replacement_part);
        }

        String k = key.toLowerCase(Locale.ROOT);
        if (k.contains("cbc") && !k.contains("smsf")) {
            return getString(R.string.part_carbon_block_filter);
        }
        if (k.contains("sediment") || k.contains("sed")) {
            if (k.contains("smsf10") || k.contains("smsf_10")) {
                return getString(R.string.part_smsf_10u_sediment);
            }
            return getString(R.string.part_sediment_filter);
        }
        if (k.contains("aquatal")) {
            return getString(R.string.part_aquatal_unit);
        }
        if (k.contains("inline")) {
            return getString(R.string.part_inline_filter);
        }
        if (k.contains("uv")) {
            return getString(R.string.part_uv_lamp);
        }
        if (k.contains("touch")) {
            return getString(R.string.part_touch_panel);
        }
        if (k.contains("pbc") || k.contains("pcb") || k.contains("board")) {
            return getString(R.string.part_main_pbc_board);
        }
        if (k.contains("smsf1") || k.contains("smsf_1")) {
            return getString(R.string.part_smsf_1u_cbc);
        }
        if (k.contains("valve") || k.contains("way")) {
            return getString(R.string.part_way_valve);
        }

        String cleaned = k.replace("qty_", "")
                .replace("qty", "")
                .replace("_", " ")
                .trim();
        if (!cleaned.isEmpty()) {
            return cleaned.toUpperCase(Locale.ROOT);
        }

        return getString(R.string.part_replacement_part);
    }

    private String getItemSubFromKey(String key) {
        if (key == null) {
            return "0000-PART";
        }

        String k = key.toLowerCase(Locale.ROOT);
        if (k.contains("cbc") && !k.contains("smsf")) {
            return "0064-CBC";
        }
        if (k.contains("sediment") && !k.contains("smsf")) {
            return "0055-SED";
        }
        if (k.contains("aquatal")) {
            return "AQUA-UNIT";
        }
        if (k.contains("inline")) {
            return "0033-INLINE";
        }
        if (k.contains("uv")) {
            return "UV-LAMP-01";
        }
        if (k.contains("touch")) {
            return "TP-DISP-02";
        }
        if (k.contains("pbc") || k.contains("board")) {
            return "PCB-MAIN-03";
        }
        if (k.contains("smsf1") || k.contains("smsf_1")) {
            return "SMSF-01";
        }
        if (k.contains("smsf10") || k.contains("smsf_10")) {
            return "SMSF-10";
        }
        if (k.contains("valve") || k.contains("way")) {
            return "VALVE-1/4";
        }

        String cleaned = k.replace("qty_", "")
                .replace("qty", "")
                .replace("_", "-")
                .trim();
        if (!cleaned.isEmpty()) {
            return "PART-" + cleaned.toUpperCase(Locale.ROOT);
        }

        return "PART-SERIES";
    }

    private int getItemImageFromKey(String key) {
        if (key == null) {
            return R.drawable.cbc0064_carbon_black_filter;
        }

        String k = key.toLowerCase(Locale.ROOT);
        if (k.contains("cbc") && !k.contains("smsf")) {
            return R.drawable.cbc0064_carbon_black_filter;
        }
        if (k.contains("sediment") && !k.contains("smsf")) {
            return R.drawable.sediment0055_sediment_filter;
        }
        if (k.contains("aquatal")) {
            return R.drawable.AQUATAL_png;
        }
        if (k.contains("inline")) {
            return R.drawable.inline_filter;
        }
        if (k.contains("uv")) {
            return R.drawable.uv_lamp;
        }
        if (k.contains("touch")) {
            return R.drawable.touch_panel;
        }
        if (k.contains("pbc") || k.contains("board")) {
            return R.drawable.pbc_board;
        }
        if (k.contains("smsf10") || k.contains("smsf_10")) {
            return R.drawable.sediment0055_sediment_filter;
        }
        if (k.contains("smsf1") || k.contains("smsf_1")) {
            return R.drawable.cbc0064_carbon_black_filter;
        }
        if (k.contains("valve") || k.contains("way")) {
            return R.drawable._3_way_valve;
        }

        return R.drawable.cbc0064_carbon_black_filter;
    }

    private int getTechAvatarDrawable(String avatarName, String techId) {
        if (avatarName != null && !avatarName.isEmpty()) {
            if (avatarName.contains("2")) {
                return R.drawable.technician_avatar2;
            }
            if (avatarName.contains("3")) {
                return R.drawable.technician_avatar3;
            }
            if (avatarName.contains("4")) {
                return R.drawable.technician_avatar4;
            }
            if (avatarName.contains("5")) {
                return R.drawable.technician_avatar5;
            }
            if (avatarName.contains("6")) {
                return R.drawable.technician_avatar6;
            }
            if (avatarName.contains("7")) {
                return R.drawable.technician_avatar7;
            }
            if (avatarName.contains("8")) {
                return R.drawable.technician_avatar8;
            }
            return R.drawable.technician_avatar1;
        }

        if (techId != null) {
            int hash = Math.abs(techId.hashCode()) % 8;
            switch (hash) {
                case 1:
                    return R.drawable.technician_avatar2;
                case 2:
                    return R.drawable.technician_avatar3;
                case 3:
                    return R.drawable.technician_avatar4;
                case 4:
                    return R.drawable.technician_avatar5;
                case 5:
                    return R.drawable.technician_avatar6;
                case 6:
                    return R.drawable.technician_avatar7;
                case 7:
                    return R.drawable.technician_avatar8;
                default:
                    return R.drawable.technician_avatar1;
            }
        }

        return R.drawable.technician_avatar1;
    }

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        private final List<OrderItem> items;

        OrderAdapter(List<OrderItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (items == null) {
                return;
            }

            OrderItem item = items.get(position);
            if (item == null) {
                return;
            }

            if (holder.tvName != null) {
                holder.tvName.setText(item.name != null ? item.name : "");
            }

            if (holder.tvSub != null) {
                holder.tvSub.setText(item.subName != null ? item.subName : "");
            }

            if (holder.tvQty != null) {
                holder.tvQty.setText("x" + item.quantity);
            }

            if (holder.ivImage != null) {
                holder.ivImage.setImageResource(item.imgRes);
            }
        }

        @Override
        public int getItemCount() {
            if (items != null) {
                return items.size();
            }
            return 0;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvSub, tvQty;
            ImageView ivImage;

            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvItemName);
                tvSub = v.findViewById(R.id.tvItemSub);
                tvQty = v.findViewById(R.id.tvItemQty);
                ivImage = v.findViewById(R.id.ivItemImage);
            }
        }
    }

    private static class OrderItem {
        String name, subName;
        int quantity, imgRes;

        OrderItem(String n, String s, int q, int img) {
            this.name = n;
            this.subName = s;
            this.quantity = q;
            this.imgRes = img;
        }
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        View.OnClickListener trackClick = v -> {
            if (assignedTechId == null) {
                Toast.makeText(this, getString(R.string.tech_not_assigned_toast), Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isFinished = "Completed".equalsIgnoreCase(currentStatus) ||
                    "Submission".equalsIgnoreCase(currentStatus) ||
                    "Cancelled".equalsIgnoreCase(currentStatus);

            if (isFinished) {
                Toast.makeText(this, getString(R.string.ticket_finished_toast), Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent = new Intent(this, TrackServiceActivity.class);
            intent.putExtra("TECH_ID", assignedTechId);
            startActivity(intent);
        };

        if (mapTrackCard != null) {
            mapTrackCard.setOnClickListener(trackClick);
        }

        if (greaterThanIcon != null) {
            greaterThanIcon.setOnClickListener(trackClick);
        }

        View navCustHome = findViewById(R.id.navCustHome);
        if (navCustHome != null) {
            navCustHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, CustomerDashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        View navCustMessages = findViewById(R.id.navCustMessages);
        if (navCustMessages != null) {
            navCustMessages.setOnClickListener(v -> {
                startActivity(new Intent(this, CustomerChatListActivity.class));
            });
        }

        View navCustHistory = findViewById(R.id.navCustHistory);
        if (navCustHistory != null) {
            navCustHistory.setOnClickListener(v -> {
                startActivity(new Intent(this, ServiceHistoryActivity.class));
            });
        }

        View navCustProfile = findViewById(R.id.navCustProfile);
        if (navCustProfile != null) {
            navCustProfile.setOnClickListener(v -> {
                startActivity(new Intent(this, CustomerProfileActivity.class));
            });
        }
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }
}

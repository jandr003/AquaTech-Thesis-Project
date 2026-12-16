package com.example.aquatech;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WaterDropFillAnimationActivity extends AppCompatActivity {

    private WaterDropView waterWaveView;
    private CircularProgressIndicator circularProgress;
    private TextView tv_to_be_continued;
    private ImageView ivCheckIcon;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private StorageReference storageRef;

    private String ticketId;
    private String savedUri;
    private String remarks;
    private String customerName;
    private String contactNumber;
    private String address;
    private String referenceNo;
    private String date;
    private String startTime;
    private String endTime;
    private String purchaseType;
    private String unitModel;
    private String paymentMethod;
    private String bankName;
    private String bankRef;
    private String receiptUriStr;

    private boolean adminWillSchedule = false;
    private double totalAmount;
    private double latitude;
    private double longitude;
    private double serviceFee;

    private int qtyCBC;
    private int qtySediment;
    private int qtyWayValve;
    private int qtyAquatal;
    private int qtyInline;
    private int qtyUvLamp;
    private int qtyTouchPanel;
    private int qtyPbcBoard;
    private int qtySmsf1Cbc;
    private int qtySmsf10Sed;

    private boolean isFirebaseDone = false;
    private boolean isAnimationDone = false;
    private String firebaseImageUrl = "";

    private ValueAnimator pulseAnimator;

    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_water_drop_fill);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("ServiceRequests");
        storageRef = FirebaseStorage.getInstance().getReference("CustomerIDs");

        loadIntentExtras();
        initializeViews();
        startAnimations();
        geocodeAddressAndUpload();
    }

    private void loadIntentExtras() {
        Intent intent = getIntent();
        if (intent == null) {
            return;
        }

        ticketId = intent.getStringExtra("TICKET_ID");
        savedUri = intent.getStringExtra("SELECTED_ID_URI");
        remarks = intent.getStringExtra("REMARKS");
        customerName = intent.getStringExtra("CUSTOMER_NAME");
        contactNumber = intent.getStringExtra("CONTACT_NUMBER");
        address = intent.getStringExtra("ADDRESS");
        referenceNo = intent.getStringExtra("REF_NO");
        adminWillSchedule = intent.getBooleanExtra("ADMIN_WILL_SCHEDULE", false);
        date = intent.getStringExtra("DATE");
        startTime = intent.getStringExtra("START_TIME");
        endTime = intent.getStringExtra("END_TIME");
        purchaseType = intent.getStringExtra("PURCHASE_TYPE");
        totalAmount = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0);
        serviceFee = intent.getDoubleExtra("SERVICE_FEE", 0.0);
        paymentMethod = intent.getStringExtra("PAYMENT_METHOD");
        bankName = intent.getStringExtra("BANK_NAME");
        bankRef = intent.getStringExtra("BANK_REF");
        receiptUriStr = intent.getStringExtra("RECEIPT_URI");

        unitModel = intent.getStringExtra("UNIT_MODEL");
        latitude = intent.getDoubleExtra("LATITUDE", 0.0);
        longitude = intent.getDoubleExtra("LONGITUDE", 0.0);

        qtyCBC = intent.getIntExtra("QTY_CBC", 0);
        qtySediment = intent.getIntExtra("QTY_SEDIMENT", 0);
        qtyWayValve = intent.getIntExtra("QTY_WAY_VALVE", 0);
        qtyAquatal = intent.getIntExtra("QTY_AQUATAL", 0);
        qtyInline = intent.getIntExtra("QTY_INLINE", 0);
        qtyUvLamp = intent.getIntExtra("QTY_UV_LAMP", 0);
        qtyTouchPanel = intent.getIntExtra("QTY_TOUCH_PANEL", 0);
        qtyPbcBoard = intent.getIntExtra("QTY_PBC_BOARD", 0);
        qtySmsf1Cbc = intent.getIntExtra("QTY_SMSF_1_CBC", 0);
        qtySmsf10Sed = intent.getIntExtra("QTY_SMSF_10_SED", 0);
    }

    private void initializeViews() {
        waterWaveView = findViewById(R.id.waterWaveView);
        circularProgress = findViewById(R.id.circularProgress);
        tv_to_be_continued = findViewById(R.id.tv_to_be_continued);
        ivCheckIcon = findViewById(R.id.ivCheckIcon);

        if (tv_to_be_continued != null) {
            tv_to_be_continued.setTextColor(Color.parseColor("#1C4E75"));
        }
    }

    private void startAnimations() {
        pulseAnimator = ValueAnimator.ofFloat(1.0f, 1.1f);
        pulseAnimator.setDuration(500);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        pulseAnimator.addUpdateListener(animation -> {
            float scale = (float) animation.getAnimatedValue();
            if (waterWaveView != null) {
                waterWaveView.setScaleX(scale);
                waterWaveView.setScaleY(scale);
            }

            if (tv_to_be_continued != null) {
                tv_to_be_continued.setScaleX(scale);
                tv_to_be_continued.setScaleY(scale);
            }
        });

        pulseAnimator.start();

        ValueAnimator animator = ValueAnimator.ofInt(0, 100);
        animator.setDuration(4000);
        animator.setInterpolator(new LinearInterpolator());

        animator.addUpdateListener(animation -> {
            int progress = (int) animation.getAnimatedValue();
            if (waterWaveView != null) {
                waterWaveView.setWaveProgress(progress);
            }

            if (circularProgress != null) {
                circularProgress.setProgress(progress);
            }
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                showSuccessUI();
            }
        });

        animator.start();
    }

    private void showSuccessUI() {
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }

        if (circularProgress != null) {
            circularProgress.setIndicatorColor(Color.parseColor("#4CAF50"));
        }

        if (waterWaveView != null) {
            waterWaveView.animate()
                    .scaleX(0f).scaleY(0f).alpha(0f).setDuration(400)
                    .withEndAction(() -> {
                        waterWaveView.setVisibility(View.GONE);
                        if (ivCheckIcon != null) {
                            ivCheckIcon.setVisibility(View.VISIBLE);
                            ivCheckIcon.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).start();
                        }

                        if (tv_to_be_continued != null) {
                            tv_to_be_continued.setText(getString(R.string.request_sent_title));
                            tv_to_be_continued.setTextColor(Color.parseColor("#4CAF50"));
                        }

                        isAnimationDone = true;
                        checkReadyToNavigate();
                    }).start();
        }
    }

    private void geocodeAddressAndUpload() {
        if (address == null) {
            uploadRequestToFirebase();
            return;
        }

        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, new Locale("en", "PH"));
                String searchStr = address.replace("corner", "").replace("Corner", "") + ", Philippines";
                List<Address> addresses = geocoder.getFromLocationName(searchStr, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    latitude = addresses.get(0).getLatitude();
                    longitude = addresses.get(0).getLongitude();
                }
            } catch (Exception e) {
                Log.e("GEOCODE", "Geocoding failed: " + e.getMessage());
            }

            runOnUiThread(this::uploadRequestToFirebase);
        }).start();
    }

    private void uploadRequestToFirebase() {
        if (savedUri != null && !savedUri.isEmpty()) {
            uploadFile(Uri.parse(savedUri), "validIdUrl", this::uploadReceiptIfNeeded);
        } else {
            firebaseImageUrl = "None Provided";
            uploadReceiptIfNeeded();
        }
    }

    private void uploadReceiptIfNeeded() {
        if (receiptUriStr != null && !receiptUriStr.isEmpty()) {
            uploadFile(Uri.parse(receiptUriStr), "receiptUrl", this::pushDataToDatabase);
        } else {
            pushDataToDatabase();
        }
    }

    private interface UploadCallback {
        void onComplete();
    }

    private void uploadFile(Uri uri, String fieldName, UploadCallback callback) {
        if (uri == null || fieldName == null) {
            if (callback != null) {
                callback.onComplete();
            }
            return;
        }

        String fileName = (fieldName.equals("receiptUrl") ? "receipt_" : "id_") + ticketId + ".jpg";
        StorageReference fileRef = (fieldName.equals("receiptUrl") ?
                FirebaseStorage.getInstance().getReference("Receipts") :
                storageRef).child(fileName);

        fileRef.putFile(uri)
                .addOnSuccessListener(ts -> fileRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                    if (fieldName.equals("validIdUrl")) {
                        firebaseImageUrl = downloadUri.toString();
                    } else if (fieldName.equals("receiptUrl")) {
                        receiptUriStr = downloadUri.toString();
                    }

                    if (callback != null) {
                        callback.onComplete();
                    }
                }).addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onComplete();
                    }
                }))
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onComplete();
                    }
                });
    }

    private void pushDataToDatabase() {
        if (dbRef == null || ticketId == null || mAuth == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("ticketId", ticketId);
        data.put("customerName", customerName);
        data.put("contactNumber", contactNumber);
        data.put("address", address);
        data.put("referenceNo", referenceNo);
        data.put("date", date);
        data.put("startTime", startTime);
        data.put("endTime", endTime);
        data.put("adminWillSchedule", adminWillSchedule);
        data.put("timeRange", startTime + " - " + endTime);
        data.put("purchaseType", purchaseType);
        data.put("validIdUrl", firebaseImageUrl);
        data.put("paymentMethod", paymentMethod);
        data.put("serviceFee", serviceFee);

        if (paymentMethod != null && paymentMethod.equals("Bank Transfer")) {
            data.put("bankName", bankName);
            data.put("bankReference", bankRef);
            data.put("receiptUrl", receiptUriStr);
        }

        data.put("remarks", remarks);
        data.put("totalAmount", totalAmount);
        data.put("unitName", unitModel);
        data.put("status", "Open");
        data.put("userId", mAuth.getUid());
        data.put("latitude", latitude);
        data.put("longitude", longitude);
        data.put("timestamp", ServerValue.TIMESTAMP);

        data.put("qty_cbc", qtyCBC);
        data.put("qty_sediment", qtySediment);
        data.put("qty_wayvalve", qtyWayValve);
        data.put("qty_aquatal", qtyAquatal);
        data.put("qty_inline", qtyInline);
        data.put("qty_uvlamp", qtyUvLamp);
        data.put("qty_touchpanel", qtyTouchPanel);
        data.put("qty_pbcboard", qtyPbcBoard);
        data.put("qty_smsf1", qtySmsf1Cbc);
        data.put("qty_smsf10", qtySmsf10Sed);

        dbRef.child(ticketId).setValue(data).addOnCompleteListener(task -> {
            AdminDashboardActivity.addAdminLog("New Service Request Form submitted by " + customerName);

            String uid = mAuth.getUid();
            if (uid != null) {
                if (adminWillSchedule) {
                    String waitMsg = getString(R.string.notif_pending_prefix);
                    Calendar now = Calendar.getInstance();
                    int day = now.get(Calendar.DAY_OF_WEEK);
                    int hour = now.get(Calendar.HOUR_OF_DAY);

                    if ((day == Calendar.SATURDAY && hour >= 17) || day == Calendar.SUNDAY) {
                        waitMsg += getString(R.string.notif_monday_closed);
                    } else {
                        waitMsg += getString(R.string.notif_next_business_day_closed);
                    }

                    NotificationActivity.addNotification(uid, waitMsg, "SYSTEM", ticketId);
                } else {
                    NotificationActivity.addNotification(uid,
                            getString(R.string.notif_received_regular),
                            "SYSTEM", ticketId);
                }
            }

            isFirebaseDone = true;
            checkReadyToNavigate();
        });
    }

    private void checkReadyToNavigate() {
        if (isAnimationDone && isFirebaseDone) {
            new Handler(Looper.getMainLooper()).postDelayed(this::navigateToSuccess, 500);
        }
    }

    private void navigateToSuccess() {
        Intent intent = new Intent(this, ServiceRequestSuccessActivity.class);
        intent.putExtra("TICKET_ID", ticketId);
        intent.putExtra("CUSTOMER_NAME", customerName);
        intent.putExtra("CONTACT_NUMBER", contactNumber);
        intent.putExtra("ADDRESS", address);
        intent.putExtra("REF_NO", referenceNo);
        intent.putExtra("ADMIN_WILL_SCHEDULE", adminWillSchedule);
        intent.putExtra("TOTAL_AMOUNT", totalAmount);
        intent.putExtra("REMARKS", remarks);
        intent.putExtra("DATE", date);
        intent.putExtra("VALID_ID_URL", firebaseImageUrl);
        intent.putExtra("UNIT_MODEL", unitModel);
        intent.putExtra("PAYMENT_METHOD", paymentMethod);
        intent.putExtra("SERVICE_FEE", serviceFee);

        intent.putExtra("qty_wayvalve", qtyWayValve);
        intent.putExtra("qty_cbc", qtyCBC);
        intent.putExtra("qty_sediment", qtySediment);
        intent.putExtra("qty_aquatal", qtyAquatal);
        intent.putExtra("qty_inline", qtyInline);
        intent.putExtra("qty_uvlamp", qtyUvLamp);
        intent.putExtra("qty_touchpanel", qtyTouchPanel);
        intent.putExtra("qty_pbcboard", qtyPbcBoard);
        intent.putExtra("qty_smsf1", qtySmsf1Cbc);
        intent.putExtra("qty_smsf10", qtySmsf10Sed);

        if (savedUri != null && !savedUri.isEmpty()) {
            intent.putExtra("SELECTED_ID_URI", savedUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        startActivity(intent);
        finish();
    }
}

package com.example.aquatech;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UnitSelectionActivity extends AppCompatActivity {

    private static final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private CardView card1, card2, cardAdd;
    private TextView tvNoUnits;
    private View layoutEmptyState, btnAddUnit;
    private RecyclerView rvRegisteredUnits;
    private FirebaseAuth mAuth;
    private DatabaseReference unitsRef;
    private int currentUnitCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_selection);

        mAuth = FirebaseAuth.getInstance();

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        card1 = findViewById(R.id.blueCard01);
        card2 = findViewById(R.id.blueCard02);
        cardAdd = findViewById(R.id.blueCard03);
        tvNoUnits = findViewById(R.id.tvNoUnits);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        rvRegisteredUnits = findViewById(R.id.rvRegisteredUnits);
        if (rvRegisteredUnits != null) {
            rvRegisteredUnits.setLayoutManager(new LinearLayoutManager(this));
        }

        setupFirebaseListener();

        btnAddUnit = findViewById(R.id.btnAddUnit);
        View.OnClickListener addListener = v -> {
            if (currentUnitCount >= 3) {
                Toast.makeText(UnitSelectionActivity.this, "Maximum of 3 registered water purifiers allowed per account.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(UnitSelectionActivity.this, CustomerSetupActivity.class);
            startActivity(intent);
        };

        if (btnAddUnit != null) {
            btnAddUnit.setOnClickListener(addListener);
        }

        if (cardAdd != null) {
            cardAdd.setOnClickListener(addListener);
        }
    }

    private void setupFirebaseListener() {
        if (mAuth == null) {
            return;
        }

        String uid = mAuth.getUid();
        if (uid == null) {
            return;
        }

        unitsRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).child("units");
        unitsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<DataSnapshot> unitList = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        if (ds != null) {
                            unitList.add(ds);
                        }
                    }
                    updateUI(unitList);
                } else {
                    fetchLegacyUnit(uid);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchLegacyUnit(String uid) {
        if (uid == null) {
            return;
        }

        FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                if (s.exists() && s.hasChild("unitName")) {
                    updateUI_Legacy(s);
                } else {
                    if (card1 != null) {
                        card1.setVisibility(View.GONE);
                    }

                    if (card2 != null) {
                        card2.setVisibility(View.GONE);
                    }

                    if (layoutEmptyState != null) {
                        layoutEmptyState.setVisibility(View.VISIBLE);
                    }

                    if (tvNoUnits != null) {
                        tvNoUnits.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void updateUI(List<DataSnapshot> unitList) {
        currentUnitCount = unitList != null ? unitList.size() : 0;
        if (btnAddUnit != null) {
            btnAddUnit.setVisibility(currentUnitCount >= 3 ? View.GONE : View.VISIBLE);
        }

        if (unitList != null && !unitList.isEmpty()) {
            if (layoutEmptyState != null) {
                layoutEmptyState.setVisibility(View.GONE);
            }
            if (tvNoUnits != null) {
                tvNoUnits.setVisibility(View.GONE);
            }
            if (rvRegisteredUnits != null) {
                rvRegisteredUnits.setVisibility(View.VISIBLE);
                RegisteredUnitAdapter adapter = new RegisteredUnitAdapter(unitList, this::selectUnit);
                rvRegisteredUnits.setAdapter(adapter);
            }
        } else {
            if (rvRegisteredUnits != null) {
                rvRegisteredUnits.setVisibility(View.GONE);
            }
            if (layoutEmptyState != null) {
                layoutEmptyState.setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateUI_Legacy(DataSnapshot ds) {
        currentUnitCount = 1;
        if (btnAddUnit != null) {
            btnAddUnit.setVisibility(View.VISIBLE);
        }

        if (ds == null) {
            return;
        }

        if (layoutEmptyState != null) {
            layoutEmptyState.setVisibility(View.GONE);
        }

        if (tvNoUnits != null) {
            tvNoUnits.setVisibility(View.GONE);
        }

        if (card1 != null) {
            card1.setVisibility(View.VISIBLE);
        }

        if (card2 != null) {
            card2.setVisibility(View.GONE);
        }

        String name = ds.child("unitName").getValue(String.class);
        String serial = ds.child("serialNo").getValue(String.class);
        String purchase = ds.child("purchaseType").getValue(String.class);
        String referenceNo = ds.child("referenceNo").getValue(String.class);

        if (card1 != null) {
            TextView tvName = card1.findViewById(R.id.customerUnit);
            if (tvName != null) {
                tvName.setText(name != null ? name : "Unknown Unit");
            }

            TextView tvSerial = card1.findViewById(R.id.CustomerUnitSerial);
            if (tvSerial != null) {
                tvSerial.setText(serial != null ? serial : "N/A");
            }

            TextView tvPurchase = card1.findViewById(R.id.CustomerUnitPurchase);
            if (tvPurchase != null) {
                tvPurchase.setText(purchase != null ? purchase : "N/A");
            }

            card1.setOnClickListener(v -> selectUnit(name, serial, referenceNo, R.drawable.titled_design1));
        }
    }

    private void mapDataToCard(DataSnapshot ds, CardView card, int nameId, int serialId, int purchaseId, int imgId) {
        if (ds == null || card == null) {
            return;
        }

        String name = ds.child("unitName").getValue(String.class);
        String serial = ds.child("serialNo").getValue(String.class);
        String purchase = ds.child("purchaseType").getValue(String.class);
        String referenceNo = ds.child("referenceNo").getValue(String.class);
        Integer imgRes = ds.child("unitImageRes").getValue(Integer.class);

        TextView tvName = card.findViewById(nameId);
        if (tvName != null) {
            tvName.setText(name != null ? name : "Unknown Unit");
        }

        TextView tvSerial = card.findViewById(serialId);
        if (tvSerial != null) {
            tvSerial.setText(serial != null ? serial : "N/A");
        }

        TextView tvPurchase = card.findViewById(purchaseId);
        if (tvPurchase != null) {
            tvPurchase.setText(purchase != null ? purchase : "N/A");
        }

        ImageView imgView = card.findViewById(imgId);
        if (imgView != null && imgRes != null) {
            imgView.setImageResource(imgRes);
        }

        card.setOnClickListener(v -> selectUnit(name, serial, referenceNo, imgRes != null ? imgRes : R.drawable.titled_design1));
    }

    private void selectUnit(String name, String serial, String refNo, int imgRes) {
        if (mAuth != null) {
            String uid = mAuth.getUid();
            if (uid != null) {
                DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);
                userRef.child("unitName").setValue(name);
                userRef.child("serialNo").setValue(serial);
                userRef.child("referenceNo").setValue(refNo);
            }
        }

        Intent intent = new Intent();
        intent.putExtra("unit_name", name);
        intent.putExtra("serial_no", serial);
        intent.putExtra("reference_no", refNo);
        intent.putExtra("image_res", imgRes);
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}

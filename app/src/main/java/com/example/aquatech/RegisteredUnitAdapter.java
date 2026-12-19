package com.example.aquatech;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;

import java.util.List;

public class RegisteredUnitAdapter extends RecyclerView.Adapter<RegisteredUnitAdapter.UnitViewHolder> {

    public interface OnUnitClickListener {
        void onUnitClick(String name, String serial, String refNo, int imgRes);
    }

    private final List<DataSnapshot> unitList;
    private final OnUnitClickListener listener;

    public RegisteredUnitAdapter(List<DataSnapshot> unitList, OnUnitClickListener listener) {
        this.unitList = unitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UnitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_registered_unit, parent, false);
        return new UnitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UnitViewHolder holder, int position) {
        DataSnapshot ds = unitList.get(position);
        if (ds == null) {
            return;
        }

        String name = ds.child("unitName").getValue(String.class);
        if (name == null) {
            name = ds.child("unitModel").getValue(String.class);
        }
        if (name == null) {
            name = ds.child("name").getValue(String.class);
        }

        String serial = ds.child("serialNo").getValue(String.class);
        if (serial == null) {
            serial = ds.child("unitCode").getValue(String.class);
        }

        String purchase = ds.child("purchaseType").getValue(String.class);
        if (purchase == null) {
            purchase = ds.child("typeOfPurchase").getValue(String.class);
        }

        String referenceNo = ds.child("referenceNo").getValue(String.class);
        if (referenceNo == null) {
            referenceNo = ds.child("sroNumber").getValue(String.class);
        }

        Integer imgResVal = ds.child("unitImageRes").getValue(Integer.class);
        int imgRes = R.drawable.titled_design1;
        if (imgResVal != null && imgResVal != 0) {
            imgRes = imgResVal;
        } else if (name != null) {
            String upper = name.toUpperCase();
            if (upper.contains("SLIM")) {
                imgRes = R.drawable.titled_design2;
            } else if (upper.contains("COUNTER")) {
                imgRes = R.drawable.titled_design3;
            } else if (upper.contains("STANDING") || upper.contains("ST")) {
                imgRes = R.drawable.titled_design4;
            }
        }

        if (holder.tvUnitModelName != null) {
            holder.tvUnitModelName.setText(name != null ? name : "Water Purifier");
        }

        if (holder.tvUnitSroNumber != null) {
            holder.tvUnitSroNumber.setText(referenceNo != null ? referenceNo : "N/A");
        }

        if (holder.tvUnitCodeSerial != null) {
            holder.tvUnitCodeSerial.setText(serial != null ? serial : "N/A");
        }

        if (holder.tvUnitPurchaseType != null) {
            holder.tvUnitPurchaseType.setText(purchase != null ? purchase.toUpperCase() : "SUBSCRIPTION");
        }

        if (holder.imgDispenser != null) {
            holder.imgDispenser.setImageResource(imgRes);
        }

        final String finalName = name;
        final String finalSerial = serial;
        final String finalRefNo = referenceNo;
        final int finalImgRes = imgRes;

        if (holder.cardUnitRoot != null) {
            holder.cardUnitRoot.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUnitClick(finalName, finalSerial, finalRefNo, finalImgRes);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return unitList != null ? unitList.size() : 0;
    }

    public static class UnitViewHolder extends RecyclerView.ViewHolder {
        CardView cardUnitRoot;
        ImageView imgDispenser;
        TextView tvUnitModelName, tvUnitSroNumber, tvUnitCodeSerial, tvUnitPurchaseType;

        public UnitViewHolder(@NonNull View itemView) {
            super(itemView);
            cardUnitRoot = itemView.findViewById(R.id.cardUnitRoot);
            imgDispenser = itemView.findViewById(R.id.imgDispenser);
            tvUnitModelName = itemView.findViewById(R.id.tvUnitModelName);
            tvUnitSroNumber = itemView.findViewById(R.id.tvUnitSroNumber);
            tvUnitCodeSerial = itemView.findViewById(R.id.tvUnitCodeSerial);
            tvUnitPurchaseType = itemView.findViewById(R.id.tvUnitPurchaseType);
        }
    }
}

package com.example.aquatech;

import com.google.firebase.database.DataSnapshot;

public class ServiceRequestFirebaseListener {

    public interface OnCustomerDetailsLoaded {
        void onLoaded(String fullName, String mobile, String address, String refNo, Double latitude, Double longitude);
    }

    public static void parseCustomerSnapshot(DataSnapshot snapshot, OnCustomerDetailsLoaded callback) {
        if (snapshot == null || !snapshot.exists() || callback == null) {
            return;
        }

        String name = snapshot.child("fullName").getValue(String.class);
        if (name == null) {
            name = snapshot.child("name").getValue(String.class);
        }

        String mobile = snapshot.child("mobile").getValue(String.class);
        if (mobile == null) {
            mobile = snapshot.child("phone").getValue(String.class);
        }

        String address = snapshot.child("address").getValue(String.class);
        String refNo = snapshot.child("referenceNo").getValue(String.class);

        Double lat = snapshot.child("latitude").getValue(Double.class);
        Double lng = snapshot.child("longitude").getValue(Double.class);

        callback.onLoaded(name, mobile, address, refNo, lat, lng);
    }
}

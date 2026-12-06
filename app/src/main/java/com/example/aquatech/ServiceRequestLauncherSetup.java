package com.example.aquatech;

import android.content.Intent;

public class ServiceRequestLauncherSetup {

    public interface OnMapLocationResultListener {
        void onLocationResult(String address, double latitude, double longitude);
    }

    public static void parseMapResult(Intent intent, OnMapLocationResultListener listener) {
        if (intent == null || listener == null) {
            return;
        }

        String address = intent.getStringExtra("ADDRESS");
        double lat = intent.getDoubleExtra("LAT", 0.0);
        double lng = intent.getDoubleExtra("LNG", 0.0);

        listener.onLocationResult(address, lat, lng);
    }
}

package com.example.aquatech;

import android.app.Activity;
import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.util.Log;

import java.util.List;
import java.util.Locale;

public class ServiceRequestMapLocationPicker {

    public interface OnGeocodeCompletedListener {
        void onGeocoded(double latitude, double longitude);
    }

    public static void geocodeAddressAsync(Context context, String addressInput, OnGeocodeCompletedListener listener) {
        if (context == null || addressInput == null || addressInput.trim().isEmpty() || listener == null) {
            if (listener != null) {
                listener.onGeocoded(0.0, 0.0);
            }
            return;
        }

        new Thread(() -> {
            double lat = 0.0;
            double lng = 0.0;
            try {
                Geocoder geocoder = new Geocoder(context, new Locale("en", "PH"));
                List<Address> addresses = geocoder.getFromLocationName(addressInput + ", Philippines", 1);
                if (addresses != null && !addresses.isEmpty()) {
                    lat = addresses.get(0).getLatitude();
                    lng = addresses.get(0).getLongitude();
                }
            } catch (Exception e) {
                Log.e("AQUATECH_GEOCODER", "Geocoding Resolution Warning: Failed to resolve coordinates for address input - " + e.getMessage());
            }

            final double finalLat = lat;
            final double finalLng = lng;

            if (context instanceof Activity) {
                ((Activity) context).runOnUiThread(() -> listener.onGeocoded(finalLat, finalLng));
            } else {
                listener.onGeocoded(finalLat, finalLng);
            }
        }).start();
    }
}

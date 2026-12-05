package com.example.aquatech;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import org.osmdroid.util.GeoPoint;

import java.util.List;
import java.util.Locale;

public class ServiceRequestMapHelper {

    public static GeoPoint geocodeAddress(Context context, String inputAddress) {
        if (context == null || inputAddress == null || inputAddress.trim().isEmpty()) {
            return null;
        }

        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocationName(inputAddress + ", Philippines", 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address location = addresses.get(0);
                return new GeoPoint(location.getLatitude(), location.getLongitude());
            }
        } catch (Exception ignored) {}

        return null;
    }
}

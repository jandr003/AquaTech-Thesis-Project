package com.example.aquatech;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

public class ServiceRequestDialogHelper {

    public static void showTimeWarningDialog(Context context, Runnable onConfirm) {
        if (context == null) {
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("Preferred Schedule Conflict")
                .setMessage("Our onsite services are strictly available from 8:00 AM to 5:00 PM, Monday to Saturday. Please select a time within these operating hours.")
                .setPositiveButton("OK", (dialog, which) -> {
                    if (onConfirm != null) {
                        onConfirm.run();
                    }
                })
                .show();
    }

    public static void showHelpDialog(Context context) {
        if (context == null) {
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("AquaTech Assistance")
                .setMessage("Need help with booking your water purifier service? Contact our 24/7 hotline or chat with AquaBuddy AI for live guidance.")
                .setPositiveButton("Got it", null)
                .show();
    }
}

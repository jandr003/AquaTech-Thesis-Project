package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class ServiceRequestSupportHelper {

    public static void showHelpDialog(Context context) {
        if (context == null) {
            return;
        }

        String[] options = {"Call Support", "Message Support", "FAQ Guide", "Our Office"};
        new AlertDialog.Builder(context)
                .setTitle("Support Center")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent i = new Intent(Intent.ACTION_DIAL);
                        i.setData(Uri.parse("tel:09171234567"));
                        context.startActivity(i);
                    } else if (which == 1) {
                        Toast.makeText(context, "Support chat opening...", Toast.LENGTH_SHORT).show();
                    } else if (which == 2) {
                        showFAQs(context);
                    } else if (which == 3) {
                        new AlertDialog.Builder(context)
                                .setTitle("Office Headquarters")
                                .setMessage("Aqua SmartGuard Corp.\nGF, Makati City, 1209 Metro Manila\nPhone: +63 917 123 4567")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    public static void showFAQs(Context context) {
        if (context == null) {
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("Quick Service Guide")
                .setMessage("• Process: Fill info > Pick schedule > Select items > Choose payment.\n\n" +
                        "• Office Hours: Service is only available from 8:00 AM to 5:00 PM.\n\n" +
                        "• ID Upload: Attaching a valid ID helps us verify your request faster.\n\n" +
                        "• Payment: For Bank Transfers, please upload your receipt for verification.")
                .setPositiveButton("Got it", null)
                .show();
    }
}

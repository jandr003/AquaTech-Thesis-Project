package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class ServiceRequestIntentBuilder {

    public static Intent buildAnimationIntent(
            Context context,
            String ticketId,
            String customerName,
            String contactNumber,
            boolean adminWillSchedule,
            String address,
            String refNo,
            String date,
            String startTime,
            String endTime,
            String remarks,
            double totalAmount,
            double serviceFee,
            String paymentMethod,
            String bankName,
            String bankRef,
            Uri receiptUri,
            String unitModel,
            double latitude,
            double longitude,
            Uri selectedIdUri
    ) {
        Intent intent = new Intent(context, WaterDropFillAnimationActivity.class);
        intent.putExtra("TICKET_ID", ticketId);
        intent.putExtra("CUSTOMER_NAME", customerName);
        intent.putExtra("CONTACT_NUMBER", contactNumber);
        intent.putExtra("ADMIN_WILL_SCHEDULE", adminWillSchedule);
        intent.putExtra("ADDRESS", address);
        intent.putExtra("REF_NO", refNo);
        intent.putExtra("DATE", date);
        intent.putExtra("START_TIME", startTime);
        intent.putExtra("END_TIME", endTime);
        intent.putExtra("REMARKS", remarks);
        intent.putExtra("TOTAL_AMOUNT", totalAmount);
        intent.putExtra("SERVICE_FEE", serviceFee);
        intent.putExtra("PAYMENT_METHOD", paymentMethod);
        intent.putExtra("BANK_NAME", bankName);
        intent.putExtra("BANK_REF", bankRef);

        if (receiptUri != null) {
            intent.putExtra("RECEIPT_URI", receiptUri.toString());
        }

        intent.putExtra("UNIT_MODEL", unitModel);
        intent.putExtra("LATITUDE", latitude);
        intent.putExtra("LONGITUDE", longitude);

        if (selectedIdUri != null) {
            intent.putExtra("SELECTED_ID_URI", selectedIdUri.toString());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        return intent;
    }
}

package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class ServiceRequestFormSubmitter {

    public static void submitRequest(
            Context context,
            String customerName,
            String contactNumber,
            boolean adminWillSchedule,
            String address,
            String refNo,
            String date,
            String startTime,
            String endTime,
            String remarks,
            int itemsTotal,
            int serviceFee,
            String selectedPartsSummary,
            String paymentMethod,
            String bankName,
            String bankRef,
            Uri receiptUri,
            String unitModel,
            double latitude,
            double longitude,
            Uri photoUri,
            int qtyCbc,
            int qtySediment,
            int qtyAquatal,
            int qtyInline,
            int qtyUvLamp,
            int qtyTouchPanel,
            int qtyPbcBoard,
            int qtySmsf1,
            int qtySmsf10,
            int qtyWayValve
    ) {
        if (context == null) {
            return;
        }

        String ticketId = ServiceRequestTicketManager.generateTicketId();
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
        intent.putExtra("TOTAL_AMOUNT", (double) (itemsTotal + serviceFee));
        intent.putExtra("SERVICE_FEE", (double) serviceFee);
        intent.putExtra("SELECTED_PARTS_SUMMARY", selectedPartsSummary);
        intent.putExtra("PAYMENT_METHOD", paymentMethod);
        intent.putExtra("BANK_NAME", bankName);
        intent.putExtra("BANK_REF", bankRef);

        if (receiptUri != null) {
            intent.putExtra("RECEIPT_URI", receiptUri.toString());
        }

        intent.putExtra("UNIT_MODEL", unitModel);
        intent.putExtra("LATITUDE", latitude);
        intent.putExtra("LONGITUDE", longitude);

        if (photoUri != null) {
            intent.putExtra("SELECTED_ID_URI", photoUri.toString());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        intent.putExtra("QTY_CBC", qtyCbc);
        intent.putExtra("QTY_SEDIMENT", qtySediment);
        intent.putExtra("QTY_AQUATAL", qtyAquatal);
        intent.putExtra("QTY_INLINE", qtyInline);
        intent.putExtra("QTY_UV_LAMP", qtyUvLamp);
        intent.putExtra("QTY_TOUCH_PANEL", qtyTouchPanel);
        intent.putExtra("QTY_PBC_BOARD", qtyPbcBoard);
        intent.putExtra("QTY_SMSF_1_CBC", qtySmsf1);
        intent.putExtra("QTY_SMSF_10_SED", qtySmsf10);
        intent.putExtra("QTY_WAY_VALVE", qtyWayValve);

        context.startActivity(intent);
    }
}

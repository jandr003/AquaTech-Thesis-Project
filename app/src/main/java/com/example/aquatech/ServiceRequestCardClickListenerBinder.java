package com.example.aquatech;

import android.app.Activity;
import android.view.View;

public class ServiceRequestCardClickListenerBinder {

    public interface OnUploadTriggerListener {
        void onTriggerUpload(boolean isReceipt);
    }

    public static void bindUploadTriggers(
            Activity activity,
            View btnUploadReceipt,
            View customerCard,
            View idPlaceholder,
            View takePhotoOrUpload,
            OnUploadTriggerListener listener
    ) {
        if (activity == null || listener == null) {
            return;
        }

        if (btnUploadReceipt != null) {
            btnUploadReceipt.setOnClickListener(v -> listener.onTriggerUpload(true));
        }

        View.OnClickListener idTrigger = v -> listener.onTriggerUpload(false);

        if (customerCard != null) {
            customerCard.setOnClickListener(idTrigger);
        }

        if (idPlaceholder != null) {
            idPlaceholder.setOnClickListener(idTrigger);
        }

        if (takePhotoOrUpload != null) {
            takePhotoOrUpload.setOnClickListener(idTrigger);
        }
    }
}

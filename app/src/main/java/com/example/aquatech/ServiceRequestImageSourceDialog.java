package com.example.aquatech;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

public class ServiceRequestImageSourceDialog {

    public interface OnImageSourceSelectedListener {
        void onCameraSelected();
        void onGallerySelected();
        void onFileSelected();
    }

    public static void showSourceDialog(Context context, OnImageSourceSelectedListener listener) {
        if (context == null || listener == null) {
            return;
        }

        String[] options = {"Take a Photo (Camera)", "Choose from Gallery", "Select from Files"};
        new AlertDialog.Builder(context)
                .setTitle("Select Image Source")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        listener.onCameraSelected();
                    } else if (which == 1) {
                        listener.onGallerySelected();
                    } else if (which == 2) {
                        listener.onFileSelected();
                    }
                })
                .show();
    }
}

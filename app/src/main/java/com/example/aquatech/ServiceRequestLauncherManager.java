package com.example.aquatech;

import android.net.Uri;

public class ServiceRequestLauncherManager {

    public interface OnPhotoResultListener {
        void onPhotoReady(Uri uri, boolean isReceipt);
    }

    public static void handleCameraResult(boolean success, Uri photoUri, boolean isUploadingReceipt, OnPhotoResultListener listener) {
        if (success && photoUri != null && listener != null) {
            listener.onPhotoReady(photoUri, isUploadingReceipt);
        }
    }

    public static void handleGalleryResult(Uri uri, boolean isUploadingReceipt, OnPhotoResultListener listener) {
        if (uri != null && listener != null) {
            listener.onPhotoReady(uri, isUploadingReceipt);
        }
    }
}

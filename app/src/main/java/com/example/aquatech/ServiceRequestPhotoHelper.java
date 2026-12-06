package com.example.aquatech;

import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class ServiceRequestPhotoHelper {

    public static void showPreviewImage(Context context, Uri uri, ImageView imgPreview, View placeholder) {
        if (imgPreview != null) {
            imgPreview.setVisibility(View.VISIBLE);
        }

        if (placeholder != null) {
            placeholder.setVisibility(View.GONE);
        }

        if (context != null && imgPreview != null && uri != null) {
            Glide.with(context)
                    .load(uri)
                    .fitCenter()
                    .into(imgPreview);
        }
    }

    public static void showReceiptPreviewImage(Context context, Uri uri, ImageView imgReceiptPreview, View receiptPlaceholder) {
        if (imgReceiptPreview != null) {
            imgReceiptPreview.setVisibility(View.VISIBLE);
        }

        if (receiptPlaceholder != null) {
            receiptPlaceholder.setVisibility(View.GONE);
        }

        if (context != null && imgReceiptPreview != null && uri != null) {
            Glide.with(context)
                    .load(uri)
                    .centerCrop()
                    .into(imgReceiptPreview);
        }
    }
}

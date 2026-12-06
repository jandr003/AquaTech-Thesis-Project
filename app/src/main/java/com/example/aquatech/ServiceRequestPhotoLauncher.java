package com.example.aquatech;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class ServiceRequestPhotoLauncher {

    public static void bindPhotoPreview(Context context, Uri photoUri, ImageView imgPreview) {
        if (context == null || photoUri == null || imgPreview == null) {
            return;
        }

        Glide.with(context)
                .load(photoUri)
                .centerCrop()
                .into(imgPreview);
    }
}

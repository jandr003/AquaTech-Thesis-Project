package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.util.Locale;

public class VideoSharedMediaHelper {

    public static boolean isVideoMessage(ChatMessage msg) {
        if (msg == null) {
            return false;
        }

        String name = msg.getFileName() != null ? msg.getFileName().toLowerCase(Locale.ROOT) : "";
        String text = msg.getText() != null ? msg.getText().toLowerCase(Locale.ROOT) : "";
        String url = msg.getFileUrl() != null ? msg.getFileUrl().toLowerCase(Locale.ROOT) : "";
        String uri = msg.getFileUri() != null ? msg.getFileUri().toLowerCase(Locale.ROOT) : "";

        return name.endsWith(".mp4") || name.endsWith(".mov") || name.endsWith(".avi") || name.endsWith(".mkv") ||
                url.endsWith(".mp4") || url.endsWith(".mov") || url.endsWith(".avi") || url.endsWith(".mkv") ||
                uri.endsWith(".mp4") || uri.endsWith(".mov") || uri.endsWith(".avi") || uri.endsWith(".mkv") ||
                text.contains(".mp4") || text.contains(".mov");
    }

    public static String formatVideoTitle(ChatMessage msg) {
        if (msg == null) {
            return "Video Attachment";
        }
        String name = msg.getFileName();
        if (name != null && !name.isEmpty()) {
            return name;
        }
        String url = msg.getFileUrl() != null ? msg.getFileUrl() : msg.getFileUri();
        if (url != null && url.contains("/")) {
            String sub = url.substring(url.lastIndexOf("/") + 1);
            if (sub.contains("?")) {
                sub = sub.substring(0, sub.indexOf("?"));
            }
            if (!sub.isEmpty()) {
                return sub;
            }
        }
        return "Video Attachment";
    }

    public static void openVideoPlayer(Context context, String videoUrl) {
        if (context == null || videoUrl == null || videoUrl.isEmpty()) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse(videoUrl), "video/*");
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Opening video...", Toast.LENGTH_SHORT).show();
        }
    }
}

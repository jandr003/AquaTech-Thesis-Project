package com.example.aquatech;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SharedMediaAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_GRID = 0;
    private static final int VIEW_TYPE_LIST = 1;

    private final List<ChatMessage> mediaList;
    private Context context;

    public SharedMediaAdapter(List<ChatMessage> mediaList) {
        this.mediaList = mediaList;
    }

    private static boolean isDocumentFile(ChatMessage msg) {
        if (msg == null) {
            return false;
        }

        boolean hasFileFlag = msg.isFile();
        String name = msg.getFileName() != null ?
                msg.getFileName().toLowerCase() : "";
        String text = msg.getText() != null ?
                msg.getText().toLowerCase() : "";
        String url = msg.getFileUrl() != null ?
                msg.getFileUrl().toLowerCase() : "";

        boolean isImage = name.endsWith(".jpg") ||
                name.endsWith(".jpeg") ||
                name.endsWith(".png") ||
                name.endsWith(".gif") ||
                name.endsWith(".webp") ||
                url.endsWith(".jpg") ||
                url.endsWith(".jpeg") ||
                url.endsWith(".png") ||
                url.endsWith(".gif") ||
                url.endsWith(".webp");

        boolean hasDocExt = name.contains(".pdf") ||
                name.contains(".doc") ||
                name.contains(".docx") ||
                name.contains(".xls") ||
                name.contains(".xlsx") ||
                name.contains(".ppt") ||
                name.contains(".pptx") ||
                name.contains(".txt") ||
                name.contains(".zip") ||
                name.contains(".rar") ||
                name.contains(".csv") ||
                text.contains(".pdf") ||
                text.contains(".doc") ||
                text.contains(".docx") ||
                text.contains(".xls") ||
                text.contains(".xlsx") ||
                url.contains(".pdf") ||
                url.contains(".doc") ||
                url.contains(".docx");

        boolean isAttachedDoc = text.contains("attached document") ||
                text.contains("pdf") ||
                text.contains("document") ||
                text.contains("file");

        return (hasFileFlag && !isImage) ||
                hasDocExt ||
                (isAttachedDoc && !isImage);
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage msg = mediaList.get(position);
        if (msg == null) {
            return VIEW_TYPE_GRID;
        }

        boolean isDoc = isDocumentFile(msg);
        boolean isLink = msg.getText() != null &&
                msg.getText().contains("http") &&
                !isDoc;

        return (isDoc || isLink) ? VIEW_TYPE_LIST : VIEW_TYPE_GRID;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        if (viewType == VIEW_TYPE_LIST) {
            View view = LayoutInflater.from(context).inflate(
                    R.layout.item_shared_file_row, parent, false);
            return new ListViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(
                    R.layout.item_shared_media, parent, false);
            return new GridViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = mediaList.get(position);
        if (msg == null) {
            return;
        }

        String uriStr = msg.getFileUri();
        String name = msg.getFileName();
        String text = msg.getText();
        String url = msg.getFileUrl();

        boolean isDoc = isDocumentFile(msg);
        boolean isLink = text != null &&
                text.contains("http") &&
                !isDoc;

        if (holder instanceof ListViewHolder) {
            ListViewHolder listHolder = (ListViewHolder) holder;
            if (listHolder.tvFileName != null) {
                if (isLink) {
                    listHolder.tvFileName.setText(
                            text != null ? text : "Web Link");
                } else {
                    String displayName = name;
                    if (displayName == null || displayName.isEmpty()) {
                        String target = uriStr != null ? uriStr :
                                (url != null ? url : text);
                        if (target != null && target.contains("/")) {
                            displayName = target.substring(
                                    target.lastIndexOf("/") + 1);
                            if (displayName.contains("?")) {
                                displayName = displayName.substring(
                                        0, displayName.indexOf("?"));
                            }
                        }
                    }
                    if (displayName == null || displayName.isEmpty() ||
                            displayName.contains("http")) {
                        displayName = "Document File";
                    }
                    listHolder.tvFileName.setText(displayName);
                }
            }

            if (listHolder.tvFileDate != null) {
                long ts = msg.getTimestamp();
                if (ts > 0) {
                    SimpleDateFormat fmt = new SimpleDateFormat(
                            "MMM dd, yyyy, h:mm a", Locale.getDefault());
                    listHolder.tvFileDate.setText(fmt.format(new Date(ts)));
                } else {
                    listHolder.tvFileDate.setText("Recently sent");
                }
            }

            listHolder.itemView.setOnClickListener(v -> {
                String targetUri = uriStr != null ? uriStr : url;
                if (targetUri != null && !targetUri.isEmpty()) {
                    try {
                        if (context != null) {
                            Intent intent = new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(targetUri));
                            context.startActivity(intent);
                        }
                    } catch (Exception e) {
                        if (context != null) {
                            Toast.makeText(
                                    context,
                                    "Opening item...",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        } else if (holder instanceof GridViewHolder) {
            GridViewHolder gridHolder = (GridViewHolder) holder;
            if (gridHolder.docOverlay != null) {
                gridHolder.docOverlay.setVisibility(View.GONE);
            }
            if (gridHolder.ivThumb != null) {
                gridHolder.ivThumb.setVisibility(View.VISIBLE);
                if (uriStr != null && !uriStr.isEmpty() &&
                        context != null) {
                    Glide.with(context)
                            .load(uriStr)
                            .centerCrop()
                            .placeholder(
                                    R.drawable.maintenance_technician1)
                            .into(gridHolder.ivThumb);
                }
            }

            gridHolder.itemView.setOnClickListener(v -> {
                if (uriStr != null && !uriStr.isEmpty() &&
                        context != null) {
                    showFullScreenImageDialog(context, uriStr);
                }
            });
        }
    }

    private void showFullScreenImageDialog(Context ctx, String imageUrl) {
        if (ctx == null) {
            return;
        }

        Dialog dialog = new Dialog(
                ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout layout = new FrameLayout(ctx);
        layout.setBackgroundColor(Color.BLACK);
        layout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView imageView = new ImageView(ctx);
        imageView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        Glide.with(ctx)
                .load(imageUrl)
                .placeholder(R.drawable.maintenance_technician1)
                .into(imageView);

        ImageView btnClose = new ImageView(ctx);
        int size = (int) (40 * ctx.getResources()
                .getDisplayMetrics().density);
        int margin = (int) (16 * ctx.getResources()
                .getDisplayMetrics().density);
        FrameLayout.LayoutParams closeParams =
                new FrameLayout.LayoutParams(size, size);
        closeParams.gravity = Gravity.TOP | Gravity.END;
        closeParams.setMargins(
                margin, margin + 24, margin, margin);
        btnClose.setLayoutParams(closeParams);
        btnClose.setImageResource(R.drawable.exit);
        btnClose.setColorFilter(Color.WHITE);
        btnClose.setPadding(8, 8, 8, 8);
        btnClose.setOnClickListener(v -> dialog.dismiss());

        layout.addView(imageView);
        layout.addView(btnClose);

        imageView.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(layout);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.BLACK));
        }
        dialog.show();
    }

    @Override
    public int getItemCount() {
        if (mediaList != null) {
            return mediaList.size();
        }
        return 0;
    }

    public static class GridViewHolder
            extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        LinearLayout docOverlay;
        TextView tvName;

        public GridViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(
                    R.id.ivSharedMediaThumb);
            docOverlay = itemView.findViewById(
                    R.id.sharedMediaDocOverlay);
            tvName = itemView.findViewById(
                    R.id.tvSharedMediaName);
        }
    }

    public static class ListViewHolder
            extends RecyclerView.ViewHolder {
        TextView tvFileName;
        TextView tvFileDate;

        public ListViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(
                    R.id.tvSharedFileName);
            tvFileDate = itemView.findViewById(
                    R.id.tvSharedFileDate);
        }
    }
}

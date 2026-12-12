package com.example.aquatech;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class GroupSharedMediaActivity extends AppCompatActivity {

    private RecyclerView rvMedia;
    private TextView tvEmpty;
    private LinearLayout tabMedia, tabFiles, tabLinks;
    private ImageView ivTabMediaIcon, ivTabFilesIcon, ivTabLinksIcon;
    private TextView tvTabMediaLabel, tvTabFilesLabel, tvTabLinksLabel;

    private SharedMediaAdapter mediaAdapter;
    private final List<ChatMessage> mediaList = new ArrayList<>();
    private final List<ChatMessage> masterMediaList = new ArrayList<>();

    private int currentTab = 1;
    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_shared_media);

        setupStatusBar();
        initializeViews();
        selectTab(1);
        loadGroupMediaData();
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }

    private void initializeViews() {
        View btnBack = findViewById(R.id.btnBackSharedMedia);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        rvMedia = findViewById(R.id.rvSharedMediaGrid);
        tvEmpty = findViewById(R.id.tvEmptySharedGallery);

        tabMedia = findViewById(R.id.tabMedia);
        tabFiles = findViewById(R.id.tabFiles);
        tabLinks = findViewById(R.id.tabLinks);

        ivTabMediaIcon = findViewById(R.id.ivTabMediaIcon);
        ivTabFilesIcon = findViewById(R.id.ivTabFilesIcon);
        ivTabLinksIcon = findViewById(R.id.ivTabLinksIcon);

        tvTabMediaLabel = findViewById(R.id.tvTabMediaLabel);
        tvTabFilesLabel = findViewById(R.id.tvTabFilesLabel);
        tvTabLinksLabel = findViewById(R.id.tvTabLinksLabel);

        if (tabMedia != null) {
            tabMedia.setOnClickListener(v -> selectTab(1));
        }

        if (tabFiles != null) {
            tabFiles.setOnClickListener(v -> selectTab(2));
        }

        if (tabLinks != null) {
            tabLinks.setOnClickListener(v -> selectTab(3));
        }

        String chatId = getIntent().getStringExtra("CHAT_ID");
        boolean isGroupChat = (chatId == null || chatId.isEmpty() || chatId.contains("TechniciansTeam") || chatId.contains("GroupChat"));

        MaterialCardView chipSharedBy = findViewById(R.id.chipSharedBy);
        if (chipSharedBy != null) {
            if (isGroupChat) {
                chipSharedBy.setVisibility(View.VISIBLE);
                chipSharedBy.setOnClickListener(v -> showSharedByFilterDialog());
            } else {
                chipSharedBy.setVisibility(View.GONE);
            }
        }

        MaterialCardView chipPhotos = findViewById(R.id.chipPhotos);
        MaterialCardView chipVideos = findViewById(R.id.chipVideos);
        TextView tvChipPhotos = findViewById(R.id.tvChipPhotosText);
        TextView tvChipVideos = findViewById(R.id.tvChipVideosText);

        if (chipPhotos != null) {
            chipPhotos.setOnClickListener(v -> {
                chipPhotos.setCardBackgroundColor(Color.parseColor("#E0F2FE"));
                if (tvChipPhotos != null) {
                    tvChipPhotos.setText("Photos ✕");
                    tvChipPhotos.setTextColor(Color.parseColor("#2196F3"));
                }
                if (chipVideos != null) {
                    chipVideos.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
                }
                if (tvChipVideos != null) {
                    tvChipVideos.setText("Videos");
                    tvChipVideos.setTextColor(Color.parseColor("#0F172A"));
                }
            });
        }

        if (chipVideos != null) {
            chipVideos.setOnClickListener(v -> {
                chipVideos.setCardBackgroundColor(Color.parseColor("#E0F2FE"));
                if (tvChipVideos != null) {
                    tvChipVideos.setText("Videos ✕");
                    tvChipVideos.setTextColor(Color.parseColor("#2196F3"));
                }
                if (chipPhotos != null) {
                    chipPhotos.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
                }
                if (tvChipPhotos != null) {
                    tvChipPhotos.setText("Photos");
                    tvChipPhotos.setTextColor(Color.parseColor("#0F172A"));
                }
            });
        }

        mediaAdapter = new SharedMediaAdapter(mediaList);
        if (rvMedia != null) {
            rvMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvMedia.setAdapter(mediaAdapter);
        }
    }

    private void selectTab(int tab) {
        currentTab = tab;
        int activeColor = Color.parseColor("#2196F3");
        int inactiveColor = Color.parseColor("#64748B");

        if (ivTabMediaIcon != null) {
            ivTabMediaIcon.setColorFilter(tab == 1 ? activeColor : inactiveColor);
        }

        if (tvTabMediaLabel != null) {
            tvTabMediaLabel.setTextColor(tab == 1 ? activeColor : inactiveColor);
        }

        if (ivTabFilesIcon != null) {
            ivTabFilesIcon.setColorFilter(tab == 2 ? activeColor : inactiveColor);
        }

        if (tvTabFilesLabel != null) {
            tvTabFilesLabel.setTextColor(tab == 2 ? activeColor : inactiveColor);
        }

        if (ivTabLinksIcon != null) {
            ivTabLinksIcon.setColorFilter(tab == 3 ? activeColor : inactiveColor);
        }

        if (tvTabLinksLabel != null) {
            tvTabLinksLabel.setTextColor(tab == 3 ? activeColor : inactiveColor);
        }

        if (rvMedia != null) {
            if (tab == 1) {
                rvMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            } else {
                rvMedia.setLayoutManager(new LinearLayoutManager(this));
            }
        }

        View chipPhotos = findViewById(R.id.chipPhotos);
        View chipVideos = findViewById(R.id.chipVideos);
        if (chipPhotos != null && chipVideos != null) {
            if (tab == 1) {
                chipPhotos.setVisibility(View.VISIBLE);
                chipVideos.setVisibility(View.VISIBLE);
            } else {
                chipPhotos.setVisibility(View.GONE);
                chipVideos.setVisibility(View.GONE);
            }
        }

        filterMediaList();
    }

    private void loadGroupMediaData() {
        String chatId = getIntent().getStringExtra("CHAT_ID");
        DatabaseReference chatRef;

        if (chatId != null && !chatId.isEmpty()) {
            chatRef = FirebaseDatabase.getInstance(DB_URL).getReference("UserChats").child(chatId).child("messages");
        } else {
            chatRef = FirebaseDatabase.getInstance(DB_URL).getReference("GroupChats").child("TechniciansTeam").child("messages");
        }

        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                masterMediaList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ChatMessage msg = ds.getValue(ChatMessage.class);
                    if (msg != null) {
                        boolean hasMedia = msg.getFileUri() != null || msg.getFileUrl() != null;
                        boolean hasLink = msg.getText() != null && msg.getText().contains("http");
                        if (hasMedia || hasLink) {
                            masterMediaList.add(msg);
                        }
                    }
                }

                filterMediaList();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void filterMediaList() {
        mediaList.clear();
        for (ChatMessage msg : masterMediaList) {
            boolean isDoc = isDocumentFile(msg);
            boolean isLink = !isDoc && !msg.isFile() && msg.getText() != null && msg.getText().contains("http");
            boolean isImage = !isDoc && !isLink;

            if (currentTab == 1 && isImage) {
                mediaList.add(msg);
            } else if (currentTab == 2 && isDoc) {
                mediaList.add(msg);
            } else if (currentTab == 3 && isLink) {
                mediaList.add(msg);
            }
        }

        if (tvEmpty != null) {
            tvEmpty.setVisibility(mediaList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (rvMedia != null) {
            rvMedia.setVisibility(mediaList.isEmpty() ? View.GONE : View.VISIBLE);
        }
        if (mediaAdapter != null) {
            mediaAdapter.notifyDataSetChanged();
        }
    }

    private static boolean isDocumentFile(ChatMessage msg) {
        if (msg == null) {
            return false;
        }

        String name = msg.getFileName() != null ? msg.getFileName().toLowerCase() : "";
        String text = msg.getText() != null ? msg.getText().toLowerCase() : "";
        String url = msg.getFileUrl() != null ? msg.getFileUrl().toLowerCase() : "";

        boolean isImage = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif") || name.endsWith(".webp") ||
                          url.endsWith(".jpg") || url.endsWith(".jpeg") || url.endsWith(".png") || url.endsWith(".gif") || url.endsWith(".webp");

        boolean isVideo = name.endsWith(".mp4") || name.endsWith(".mov") || name.endsWith(".avi") || name.endsWith(".mkv") ||
                          url.endsWith(".mp4") || url.endsWith(".mov");

        if (isImage || isVideo) {
            return false;
        }

        boolean hasFileFlag = msg.isFile();

        boolean hasDocExt = name.contains(".pdf") || name.contains(".doc") || name.contains(".docx") ||
                            name.contains(".xls") || name.contains(".xlsx") || name.contains(".ppt") ||
                            name.contains(".pptx") || name.contains(".txt") || name.contains(".zip") ||
                            name.contains(".rar") || name.contains(".csv") ||
                            text.contains(".pdf") || text.contains(".doc") || text.contains(".docx") ||
                            url.contains(".pdf") || url.contains(".doc") || url.contains(".docx");

        boolean isAttachedDoc = text.contains("attached document") || text.contains("pdf") || text.contains("document") || text.contains("file");

        return hasFileFlag || hasDocExt || isAttachedDoc;
    }

    private void showSharedByFilterDialog() {
        List<FilterMemberItem> filterItems = new ArrayList<>();
        filterItems.add(new FilterMemberItem("All Members", null));

        List<String> addedNames = new ArrayList<>();
        addedNames.add("All Members");

        for (ChatMessage msg : mediaList) {
            String name = msg.getSenderName();
            String senderId = msg.getSenderId();
            if (name != null && !name.isEmpty() && !addedNames.contains(name)) {
                addedNames.add(name);
                filterItems.add(new FilterMemberItem(name, senderId));
            }
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_shared_by_filter);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.CENTER);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageView btnClose = dialog.findViewById(R.id.btnCloseFilterDialog);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        RecyclerView rvMembers = dialog.findViewById(R.id.rvFilterMembers);
        if (rvMembers != null) {
            rvMembers.setLayoutManager(new LinearLayoutManager(this));
            FilterMemberAdapter adapter = new FilterMemberAdapter(filterItems, DB_URL, name -> {
                Toast.makeText(GroupSharedMediaActivity.this, "Filtering by: " + name, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            rvMembers.setAdapter(adapter);

            rvMembers.post(() -> {
                int approxItemHeight = (int) (64 * getResources().getDisplayMetrics().density);
                int maxVisibleItems = 4;
                int calculatedHeight = Math.min(filterItems.size(), maxVisibleItems) * approxItemHeight;
                ViewGroup.LayoutParams params = rvMembers.getLayoutParams();
                params.height = calculatedHeight;
                rvMembers.setLayoutParams(params);
            });
        }

        dialog.show();
    }

    public static class FilterMemberItem {
        private final String name;
        private final String senderId;

        public FilterMemberItem(String name, String senderId) {
            this.name = name;
            this.senderId = senderId;
        }

        public String getName() {
            return name;
        }

        public String getSenderId() {
            return senderId;
        }
    }

    private static class FilterMemberAdapter extends RecyclerView.Adapter<FilterMemberAdapter.ViewHolder> {
        private final List<FilterMemberItem> items;
        private final OnItemClickListener listener;
        private final String dbUrl;

        public interface OnItemClickListener {
            void onItemClick(String name);
        }

        public FilterMemberAdapter(List<FilterMemberItem> items, String dbUrl, OnItemClickListener listener) {
            this.items = items;
            this.dbUrl = dbUrl;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter_member, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FilterMemberItem item = items.get(position);
            if (holder.tvName != null) {
                holder.tvName.setText(item.getName());
            }

            if (item.getSenderId() != null && !item.getSenderId().isEmpty()) {
                int[] techAvatars = {
                        R.drawable.technician_avatar1,
                        R.drawable.technician_avatar2,
                        R.drawable.technician_avatar3,
                        R.drawable.technician_avatar4,
                        R.drawable.technician_avatar5,
                        R.drawable.technician_avatar6,
                        R.drawable.technician_avatar7,
                        R.drawable.technician_avatar8
                };
                int defaultAvatar = techAvatars[Math.abs(item.getSenderId().hashCode()) % techAvatars.length];

                if (holder.ivAvatar != null) {
                    holder.ivAvatar.setImageResource(defaultAvatar);
                    TechnicianIdentityHelper.attachLiveAvatarListener(dbUrl, item.getSenderId(), holder.ivAvatar);
                }
            } else {
                if (holder.ivAvatar != null) {
                    holder.ivAvatar.setImageResource(R.drawable.technician_avatar1);
                }
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item.getName());
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName;
            ImageView ivAvatar;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvFilterMemberName);
                ivAvatar = itemView.findViewById(R.id.ivFilterMemberAvatar);
            }
        }
    }
}

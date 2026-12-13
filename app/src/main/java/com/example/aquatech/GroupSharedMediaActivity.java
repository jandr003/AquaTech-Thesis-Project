package com.example.aquatech;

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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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

    private RecyclerView rvMedia, rvFiles, rvLinks, rvVideos;
    private TextView tvEmpty;
    private LinearLayout tabMedia, tabFiles, tabLinks;
    private ImageView ivTabMediaIcon, ivTabFilesIcon, ivTabLinksIcon;
    private TextView tvTabMediaLabel, tvTabFilesLabel, tvTabLinksLabel;

    private SharedMediaAdapter mediaAdapter;
    private final List<ChatMessage> mediaList = new ArrayList<>();
    private final List<ChatMessage> masterMediaList = new ArrayList<>();

    private int currentTab = 1;
    private boolean isVideoOnlyFilter = false;
    private String selectedSenderIdFilter = null;
    private String selectedSenderNameFilter = null;
    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_shared_media);

        setupStatusBar();
        initializeViews();
        int selectedTab = getIntent().getIntExtra("SELECTED_TAB", 1);
        selectTab(selectedTab);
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
        rvFiles = findViewById(R.id.rvSharedFilesList);
        rvLinks = findViewById(R.id.rvSharedLinksList);
        rvVideos = findViewById(R.id.rvSharedVideosList);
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

        MaterialCardView chipVideos = findViewById(R.id.chipVideos);
        TextView tvChipVideos = findViewById(R.id.tvChipVideosText);

        if (chipVideos != null) {
            chipVideos.setOnClickListener(v -> {
                isVideoOnlyFilter = !isVideoOnlyFilter;
                if (isVideoOnlyFilter) {
                    chipVideos.setCardBackgroundColor(ContextCompat.getColor(this, R.color.chip_selected_bg));
                    if (tvChipVideos != null) {
                        tvChipVideos.setText(R.string.videos_chip_selected);
                        tvChipVideos.setTextColor(ContextCompat.getColor(this, R.color.tab_active_blue));
                    }
                } else {
                    chipVideos.setCardBackgroundColor(ContextCompat.getColor(this, R.color.chip_unselected_bg));
                    if (tvChipVideos != null) {
                        tvChipVideos.setText(R.string.videos_filter_label);
                        tvChipVideos.setTextColor(ContextCompat.getColor(this, R.color.text_dark_slate));
                    }
                }
                selectTab(currentTab);
            });
        }

        mediaAdapter = new SharedMediaAdapter(mediaList);
        if (rvMedia != null) {
            rvMedia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvMedia.setAdapter(mediaAdapter);
        }
        if (rvFiles != null) {
            rvFiles.setLayoutManager(new LinearLayoutManager(this));
            rvFiles.setAdapter(mediaAdapter);
        }
        if (rvLinks != null) {
            rvLinks.setLayoutManager(new LinearLayoutManager(this));
            rvLinks.setAdapter(mediaAdapter);
        }
        if (rvVideos != null) {
            rvVideos.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            rvVideos.setAdapter(mediaAdapter);
        }
    }

    private void selectTab(int tab) {
        currentTab = tab;
        int activeColor = ContextCompat.getColor(this, R.color.tab_active_blue);
        int inactiveColor = ContextCompat.getColor(this, R.color.text_sub);

        boolean isVideosActive = isVideoOnlyFilter;

        if (ivTabMediaIcon != null) {
            ivTabMediaIcon.setColorFilter((tab == 1 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (tvTabMediaLabel != null) {
            tvTabMediaLabel.setTextColor((tab == 1 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (ivTabFilesIcon != null) {
            ivTabFilesIcon.setColorFilter((tab == 2 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (tvTabFilesLabel != null) {
            tvTabFilesLabel.setTextColor((tab == 2 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (ivTabLinksIcon != null) {
            ivTabLinksIcon.setColorFilter((tab == 3 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (tvTabLinksLabel != null) {
            tvTabLinksLabel.setTextColor((tab == 3 && !isVideosActive) ? activeColor : inactiveColor);
        }

        if (rvMedia != null) {
            rvMedia.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        }
        if (rvFiles != null) {
            rvFiles.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        }
        if (rvLinks != null) {
            rvLinks.setVisibility(tab == 3 ? View.VISIBLE : View.GONE);
        }

        View chipVideos = findViewById(R.id.chipVideos);
        if (chipVideos != null) {
            chipVideos.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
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
            if (selectedSenderIdFilter != null && !selectedSenderIdFilter.isEmpty()) {
                boolean matchId = msg.getSenderId() != null && msg.getSenderId().equals(selectedSenderIdFilter);
                boolean matchName = msg.getSenderName() != null && selectedSenderNameFilter != null && msg.getSenderName().equalsIgnoreCase(selectedSenderNameFilter);
                if (!matchId && !matchName) {
                    continue;
                }
            }

            boolean isDoc = isDocumentFile(msg);
            boolean isVideo = VideoSharedMediaHelper.isVideoMessage(msg);
            boolean isLink = !isDoc && !isVideo && !msg.isFile() && msg.getText() != null && msg.getText().contains("http");
            boolean isMedia = !isDoc && !isLink;

            if (currentTab == 1 && isMedia) {
                if (!isVideoOnlyFilter || isVideo) {
                    mediaList.add(msg);
                }
            } else if (currentTab == 2 && isDoc) {
                mediaList.add(msg);
            } else if (currentTab == 3 && isLink) {
                mediaList.add(msg);
            }
        }

        boolean hasItems = !mediaList.isEmpty();
        if (tvEmpty != null) {
            if (currentTab == 1) {
                tvEmpty.setText(R.string.empty_media_msg);
            } else if (currentTab == 2) {
                tvEmpty.setText(R.string.empty_files_msg);
            } else if (currentTab == 3) {
                tvEmpty.setText(R.string.empty_links_msg);
            }
            tvEmpty.setVisibility(hasItems ? View.GONE : View.VISIBLE);
        }

        if (rvMedia != null) {
            rvMedia.setVisibility((hasItems && currentTab == 1 && !isVideoOnlyFilter) ? View.VISIBLE : View.GONE);
        }
        if (rvVideos != null) {
            rvVideos.setVisibility((hasItems && currentTab == 1 && isVideoOnlyFilter) ? View.VISIBLE : View.GONE);
        }
        if (rvFiles != null) {
            rvFiles.setVisibility((hasItems && currentTab == 2) ? View.VISIBLE : View.GONE);
        }
        if (rvLinks != null) {
            rvLinks.setVisibility((hasItems && currentTab == 3) ? View.VISIBLE : View.GONE);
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

        boolean isVideo = VideoSharedMediaHelper.isVideoMessage(msg);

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
        String allMembersText = getString(R.string.all_members_filter);
        List<FilterMemberItem> filterItems = new ArrayList<>();
        filterItems.add(new FilterMemberItem(allMembersText, null));

        List<String> addedNames = new ArrayList<>();
        addedNames.add(allMembersText);

        for (ChatMessage msg : masterMediaList) {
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

        MaterialCardView chipSharedBy = findViewById(R.id.chipSharedBy);

        RecyclerView rvMembers = dialog.findViewById(R.id.rvFilterMembers);
        if (rvMembers != null) {
            rvMembers.setLayoutManager(new LinearLayoutManager(this));
            FilterMemberAdapter adapter = new FilterMemberAdapter(filterItems, DB_URL, (name, senderId) -> {
                if (senderId == null && (name == null || name.equalsIgnoreCase(allMembersText))) {
                    selectedSenderIdFilter = null;
                    selectedSenderNameFilter = null;
                    if (chipSharedBy != null) {
                        chipSharedBy.setCardBackgroundColor(ContextCompat.getColor(this, R.color.chip_unselected_bg));
                    }
                } else {
                    selectedSenderIdFilter = senderId;
                    selectedSenderNameFilter = name;
                    if (chipSharedBy != null) {
                        chipSharedBy.setCardBackgroundColor(ContextCompat.getColor(this, R.color.chip_selected_bg));
                    }
                }
                filterMediaList();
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
            void onItemClick(String name, String senderId);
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
                    listener.onItemClick(item.getName(), item.getSenderId());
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

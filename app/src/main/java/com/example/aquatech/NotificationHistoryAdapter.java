package com.example.aquatech;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class NotificationHistoryAdapter extends RecyclerView.Adapter<NotificationHistoryAdapter.ViewHolder> {

    private final Context context;
    private final List<NotificationModel> list;

    public NotificationHistoryAdapter(Context context, List<NotificationModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_notification_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationModel model = list.get(position);
        if (model == null) {
            return;
        }

        if (holder.tvTitle != null) {
            String type = model.getType() != null ? model.getType().toUpperCase() : "";
            String sender = model.getSenderName();
            String ticket = model.getTicketId();

            if ("CHAT".equalsIgnoreCase(type) || "MESSAGE".equalsIgnoreCase(type)) {
                if (sender != null && !sender.isEmpty()) {
                    holder.tvTitle.setText("Message from " + sender);
                } else {
                    holder.tvTitle.setText("Technician Message");
                }
            } else if ("CALL".equalsIgnoreCase(type)) {
                if (sender != null && !sender.isEmpty()) {
                    holder.tvTitle.setText("Incoming Call: " + sender);
                } else {
                    holder.tvTitle.setText("Voice Call Alert");
                }
            } else if ("COMPLETED".equalsIgnoreCase(type)) {
                if (ticket != null && !ticket.isEmpty()) {
                    String cleanRef = ticket.startsWith("SRO-") ? ticket.substring(4) : ticket;
                    holder.tvTitle.setText("Completed Ticket " + cleanRef);
                } else {
                    holder.tvTitle.setText("Service Completed");
                }
            } else if ("AQUABUDDY".equalsIgnoreCase(type) || "AI".equalsIgnoreCase(type)) {
                holder.tvTitle.setText("AquaBuddy Assistant");
            } else if ("ASSIGNED".equalsIgnoreCase(type) || "IN_PROGRESS".equalsIgnoreCase(type) || "DISPATCH".equalsIgnoreCase(type)) {
                if (sender != null && !sender.isEmpty()) {
                    holder.tvTitle.setText("Assigned Tech: " + sender);
                } else if (ticket != null && !ticket.isEmpty()) {
                    String cleanRef = ticket.startsWith("SRO-") ? ticket.substring(4) : ticket;
                    holder.tvTitle.setText("Dispatch Ticket " + cleanRef);
                } else {
                    holder.tvTitle.setText("Dispatch Status");
                }
            } else if ("RESCHEDULED".equalsIgnoreCase(type) || "SCHEDULE".equalsIgnoreCase(type)) {
                holder.tvTitle.setText("Service Schedule Update");
            } else {
                if (sender != null && !sender.isEmpty()) {
                    holder.tvTitle.setText("Notification from " + sender);
                } else {
                    holder.tvTitle.setText("AquaTech Notification");
                }
            }
        }

        if (holder.tvMessage != null && model.getMessage() != null) {
            holder.tvMessage.setText(Html.fromHtml(model.getMessage(), Html.FROM_HTML_MODE_LEGACY));
        }

        if (holder.tvTime != null) {
            String timeAgo = model.getTimeAgo();
            if (timeAgo != null && !timeAgo.isEmpty()) {
                holder.tvTime.setText(timeAgo);
            } else {
                holder.tvTime.setText("Just now");
            }
        }

        int resId = model.getIconResId();
        if (holder.ivIcon != null) {
            holder.ivIcon.setImageResource(resId);
            if (resId == R.drawable.ic_bell_notification && context != null) {
                holder.ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.aqua_primary));
            } else {
                holder.ivIcon.clearColorFilter();
            }
        }

        holder.itemView.setOnClickListener(v -> {
            String type = model.getType() != null ? model.getType().toUpperCase() : "";

            if ("CHAT".equalsIgnoreCase(type) || "MESSAGE".equalsIgnoreCase(type) || "CALL".equalsIgnoreCase(type) || "AQUABUDDY".equalsIgnoreCase(type) || "AI".equalsIgnoreCase(type)) {
                if (model.getId() != null && FirebaseAuth.getInstance().getCurrentUser() != null) {
                    String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                    FirebaseDatabase.getInstance("https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/")
                            .getReference("CustomerNotifications").child(uid).child(model.getId()).removeValue();
                }
            }

            if ("CHAT".equalsIgnoreCase(type) || "MESSAGE".equalsIgnoreCase(type)) {
                if (context != null) {
                    Intent intent = new Intent(context, CustomerChatActivity.class);
                    intent.putExtra("TICKET_ID", model.getTicketId());
                    context.startActivity(intent);
                }
            } else if ("AQUABUDDY".equalsIgnoreCase(type) || "AI".equalsIgnoreCase(type)) {
                if (context != null) {
                    Intent intent = new Intent(context, AquaBuddyActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                }
            } else if ("CALL".equalsIgnoreCase(type)) {
                if (context != null) {
                    Intent intent = new Intent(context, CustomerVoiceCallActivity.class);
                    intent.putExtra("TICKET_ID", model.getTicketId());
                    context.startActivity(intent);
                }
            } else if ("COMPLETED".equalsIgnoreCase(type) || "PDF".equalsIgnoreCase(type)) {
                if (context != null) {
                    Intent intent = new Intent(context, ServiceReceiptActivity.class);
                    intent.putExtra("TICKET_ID", model.getTicketId());
                    context.startActivity(intent);
                }
            } else if ("ASSIGNED".equalsIgnoreCase(type) || "IN_PROGRESS".equalsIgnoreCase(type) || "PENDING".equalsIgnoreCase(type) || "RESCHEDULED".equalsIgnoreCase(type) || "SCHEDULE".equalsIgnoreCase(type)) {
                if (context != null) {
                    Intent intent = new Intent(context, TrackServiceActivity.class);
                    intent.putExtra("TICKET_ID", model.getTicketId());
                    context.startActivity(intent);
                }
            } else if (model.getTicketId() != null && !model.getTicketId().isEmpty()) {
                if (context != null) {
                    Intent intent = new Intent(context, TrackServiceActivity.class);
                    intent.putExtra("TICKET_ID", model.getTicketId());
                    context.startActivity(intent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvMessage, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivNotifIcon);
            tvTitle = itemView.findViewById(R.id.tvNotifTitle);
            tvMessage = itemView.findViewById(R.id.tvNotifMessage);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
        }
    }
}

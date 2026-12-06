package com.example.aquatech;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ServiceRequestActiveRecordChecker {

    public interface OnRecordCheckListener {
        void onCheckCompleted(boolean hasActiveRecord, String activeTicketId);
    }

    public static void checkActiveRecords(String dbUrl, String userId, OnRecordCheckListener listener) {
        if (dbUrl == null || userId == null || listener == null) {
            if (listener != null) {
                listener.onCheckCompleted(false, null);
            }
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance(dbUrl).getReference("ServiceRequests");
        ref.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        String status = ds.child("status").getValue(String.class);
                        if (status != null) {
                            if (status.equalsIgnoreCase("Open") ||
                                    status.equalsIgnoreCase("Assigned") ||
                                    status.equalsIgnoreCase("In Progress") ||
                                    status.equalsIgnoreCase("Arrived") ||
                                    status.equalsIgnoreCase("Ongoing") ||
                                    status.equalsIgnoreCase("Pending") ||
                                    status.equalsIgnoreCase("Submission") ||
                                    status.equalsIgnoreCase("Submitted")) {

                                String ticketId = ds.child("ticketId").getValue(String.class);
                                if (ticketId == null) {
                                    ticketId = ds.getKey();
                                }
                                listener.onCheckCompleted(true, ticketId);
                                return;
                            }
                        }
                    }
                }
                listener.onCheckCompleted(false, null);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onCheckCompleted(false, null);
            }
        });
    }
}

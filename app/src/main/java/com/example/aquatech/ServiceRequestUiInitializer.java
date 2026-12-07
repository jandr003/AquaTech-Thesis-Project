package com.example.aquatech;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;

public class ServiceRequestUiInitializer {

    public interface OnTimeSelectedCallback {
        void onTimeUpdated(String start, String end);
    }

    public static void setupTimePickerTrigger(
            FragmentManager fragmentManager,
            View timeArrow,
            TextView startTimeText,
            TextView endTimeText,
            OnTimeSelectedCallback callback
    ) {
        if (timeArrow != null && fragmentManager != null) {
            timeArrow.setOnClickListener(v -> {
                AquaTimePickerDialog.showStart(fragmentManager, (startTime, endTime) -> {
                    if (startTimeText != null) {
                        startTimeText.setText(startTime);
                    }
                    if (endTimeText != null) {
                        endTimeText.setText(endTime);
                    }
                    if (callback != null) {
                        callback.onTimeUpdated(startTime, endTime);
                    }
                });
            });
        }
    }
}

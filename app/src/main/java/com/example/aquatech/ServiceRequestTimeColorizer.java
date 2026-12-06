package com.example.aquatech;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

public class ServiceRequestTimeColorizer {

    public static void applyTimeColors(
            boolean adminWillSchedule,
            boolean sInvalid,
            boolean eInvalid,
            TextView startTimeText,
            TextView endTimeText,
            View sUnderline,
            TextView serviceTimeLabel
    ) {
        if (adminWillSchedule) {
            return;
        }

        if (startTimeText != null) {
            if (sInvalid) {
                startTimeText.setTextColor(Color.RED);
                if (sUnderline != null) {
                    sUnderline.setBackgroundColor(Color.RED);
                }
            } else {
                startTimeText.setTextColor(Color.parseColor("#333333"));
                if (sUnderline != null) {
                    sUnderline.setBackgroundColor(Color.parseColor("#000000"));
                }
            }
        }

        if (endTimeText != null) {
            if (eInvalid) {
                endTimeText.setTextColor(Color.RED);
            } else {
                endTimeText.setTextColor(Color.parseColor("#333333"));
            }
        }

        if (serviceTimeLabel != null) {
            if (sInvalid || eInvalid) {
                serviceTimeLabel.setText("Preferred Service Time (8:00 AM – 5:00 PM Only)");
                serviceTimeLabel.setTextColor(Color.RED);
            } else {
                serviceTimeLabel.setText("SERVICE TIME");
                serviceTimeLabel.setTextColor(Color.parseColor("#5B5B5B"));
            }
        }
    }
}

package com.example.aquatech;

import android.content.Context;
import android.text.TextUtils;

public class ServiceRequestFormValidator {

    public interface OnValidationResultListener {
        void onValidationSuccess();
        void onValidationFailed(String errorMessage, int targetStep);
    }

    public static void validateForm(
            Context context,
            boolean adminWillSchedule,
            String address,
            String mobile,
            String startTime,
            String endTime,
            OnValidationResultListener listener
    ) {
        if (listener == null) {
            return;
        }

        if (TextUtils.isEmpty(address) || TextUtils.isEmpty(mobile)) {
            listener.onValidationFailed("Please ensure all contact details are complete.", 1);
            return;
        }

        if (!adminWillSchedule) {
            if ("---".equals(startTime) || "---".equals(endTime)) {
                listener.onValidationFailed("Please select valid service time within operating hours.", 3);
                return;
            }
        }

        listener.onValidationSuccess();
    }
}

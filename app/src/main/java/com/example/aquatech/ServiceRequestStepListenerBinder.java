package com.example.aquatech;

import android.app.Activity;
import android.view.View;

public class ServiceRequestStepListenerBinder {

    public interface OnStepNavigationListener {
        void onNextStepClicked(int currentStep);
    }

    public static void bindNavigationButtons(Activity activity, OnStepNavigationListener listener) {
        if (activity == null || listener == null) {
            return;
        }

        View btnNext1 = activity.findViewById(R.id.buttonNext);
        if (btnNext1 != null) {
            btnNext1.setOnClickListener(v -> listener.onNextStepClicked(1));
        }

        View btnNext2 = activity.findViewById(R.id.buttonNext2);
        if (btnNext2 != null) {
            btnNext2.setOnClickListener(v -> listener.onNextStepClicked(2));
        }

        View btnNext3 = activity.findViewById(R.id.buttonNext3);
        if (btnNext3 != null) {
            btnNext3.setOnClickListener(v -> listener.onNextStepClicked(3));
        }
    }
}

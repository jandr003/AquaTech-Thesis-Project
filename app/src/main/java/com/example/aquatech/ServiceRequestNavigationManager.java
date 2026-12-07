package com.example.aquatech;

import android.view.View;

public class ServiceRequestNavigationManager {

    public static int getNextStep(int currentStep) {
        return Math.min(currentStep + 1, 4);
    }

    public static int getPreviousStep(int currentStep) {
        return Math.max(currentStep - 1, 1);
    }

    public static void updateBackButtonVisibility(View btnBackNav, int currentStep) {
        if (btnBackNav != null) {
            if (currentStep > 1) {
                btnBackNav.setVisibility(View.VISIBLE);
            } else {
                btnBackNav.setVisibility(View.GONE);
            }
        }
    }
}

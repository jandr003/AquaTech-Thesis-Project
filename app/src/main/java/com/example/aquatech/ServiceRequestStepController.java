package com.example.aquatech;

import android.view.View;

public class ServiceRequestStepController {

    public static void showStep(int stepNumber, View step1, View step2, View step3, View step4, View step5) {
        if (step1 != null) {
            step1.setVisibility(stepNumber == 1 ? View.VISIBLE : View.GONE);
        }

        if (step2 != null) {
            step2.setVisibility(stepNumber == 2 ? View.VISIBLE : View.GONE);
        }

        if (step3 != null) {
            step3.setVisibility(stepNumber == 3 ? View.VISIBLE : View.GONE);
        }

        if (step4 != null) {
            step4.setVisibility(stepNumber == 4 ? View.VISIBLE : View.GONE);
        }

        if (step5 != null) {
            step5.setVisibility(stepNumber == 5 ? View.VISIBLE : View.GONE);
        }
    }
}

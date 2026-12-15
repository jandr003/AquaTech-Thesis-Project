package com.example.aquatech;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

public class ServiceRequestStepSetup {

    public static void updateStepIndicators(
            int currentStep,
            TextView tv1, View c1, TextView lb1,
            TextView tv2, View c2, TextView lb2,
            TextView tv3, View c3, TextView lb3,
            TextView tv4, View c4, TextView lb4
    ) {
        int activeColor = Color.parseColor("#2196F3");
        int inactiveColor = Color.parseColor("#CBD5E1");
        int activeTextColor = Color.parseColor("#2196F3");
        int inactiveTextColor = Color.parseColor("#94A3B8");

        updateSingleStep(currentStep > 1, currentStep == 1, tv1, c1, lb1, "1", activeColor, inactiveColor, activeTextColor, inactiveTextColor);
        updateSingleStep(currentStep > 2, currentStep == 2, tv2, c2, lb2, "2", activeColor, inactiveColor, activeTextColor, inactiveTextColor);
        updateSingleStep(currentStep > 3, currentStep == 3, tv3, c3, lb3, "3", activeColor, inactiveColor, activeTextColor, inactiveTextColor);
        updateSingleStep(currentStep > 4, currentStep == 4, tv4, c4, lb4, "4", activeColor, inactiveColor, activeTextColor, inactiveTextColor);
    }

    private static void updateSingleStep(
            boolean isCompleted,
            boolean isActive,
            TextView tv,
            View card,
            TextView label,
            String stepNumber,
            int activeColor,
            int inactiveColor,
            int activeTextColor,
            int inactiveTextColor
    ) {
        if (isCompleted) {
            ServiceRequestStepAnimator.animateCardColor(card, inactiveColor, activeColor);
            ServiceRequestStepAnimator.animateTextColor(label, inactiveTextColor, activeTextColor);
            ServiceRequestStepAnimator.animateCirclePulseAndCheckmark(card, tv, "✓");
        } else if (isActive) {
            ServiceRequestStepAnimator.animateCardColor(card, inactiveColor, activeColor);
            ServiceRequestStepAnimator.animateTextColor(label, inactiveTextColor, activeTextColor);
            ServiceRequestStepAnimator.animateCirclePulseAndCheckmark(card, tv, stepNumber);
        } else {
            ServiceRequestStepAnimator.animateCardColor(card, activeColor, inactiveColor);
            ServiceRequestStepAnimator.animateTextColor(label, activeTextColor, inactiveTextColor);
            if (tv != null) {
                tv.setText(stepNumber);
                tv.setTextColor(inactiveTextColor);
            }
        }
    }
}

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

        if (currentStep > 1) {
            setCheckmark(tv1, c1, lb1, activeColor, activeTextColor);
        } else {
            setActiveOrInactive(
                    tv1,
                    c1,
                    lb1,
                    "1",
                    currentStep == 1,
                    activeColor,
                    inactiveColor,
                    activeTextColor,
                    inactiveTextColor
            );
        }

        if (currentStep > 2) {
            setCheckmark(tv2, c2, lb2, activeColor, activeTextColor);
        } else {
            setActiveOrInactive(
                    tv2,
                    c2,
                    lb2,
                    "2",
                    currentStep == 2,
                    activeColor,
                    inactiveColor,
                    activeTextColor,
                    inactiveTextColor
            );
        }

        if (currentStep > 3) {
            setCheckmark(tv3, c3, lb3, activeColor, activeTextColor);
        } else {
            setActiveOrInactive(
                    tv3,
                    c3,
                    lb3,
                    "3",
                    currentStep == 3,
                    activeColor,
                    inactiveColor,
                    activeTextColor,
                    inactiveTextColor
            );
        }

        if (currentStep > 4) {
            setCheckmark(tv4, c4, lb4, activeColor, activeTextColor);
        } else {
            setActiveOrInactive(
                    tv4,
                    c4,
                    lb4,
                    "4",
                    currentStep == 4,
                    activeColor,
                    inactiveColor,
                    activeTextColor,
                    inactiveTextColor
            );
        }
    }

    private static void setCheckmark(
            TextView tv,
            View card,
            TextView label,
            int activeColor,
            int activeTextColor
    ) {
        if (tv != null) {
            tv.setText("✓");
            tv.setTextColor(Color.WHITE);
        }

        if (card != null) {
            card.setBackgroundColor(activeColor);
        }

        if (label != null) {
            label.setTextColor(activeTextColor);
        }
    }

    private static void setActiveOrInactive(
            TextView tv,
            View card,
            TextView label,
            String numberStr,
            boolean isActive,
            int activeColor,
            int inactiveColor,
            int activeTextColor,
            int inactiveTextColor
    ) {
        if (tv != null) {
            tv.setText(numberStr);
            if (isActive) {
                tv.setTextColor(Color.WHITE);
            } else {
                tv.setTextColor(inactiveTextColor);
            }
        }

        if (card != null) {
            if (isActive) {
                card.setBackgroundColor(activeColor);
            } else {
                card.setBackgroundColor(inactiveColor);
            }
        }

        if (label != null) {
            if (isActive) {
                label.setTextColor(activeTextColor);
            } else {
                label.setTextColor(inactiveTextColor);
            }
        }
    }
}

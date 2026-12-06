package com.example.aquatech;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

public class ServiceRequestStepUiManager {

    public static void updateStepUI(
            int currentStep,
            TextView tv1, View c1, TextView lb1,
            TextView tv2, View c2, TextView lb2,
            TextView tv3, View c3, TextView lb3,
            TextView tv4, View c4, TextView lb4,
            View l1, View l2, View l3
    ) {
        int activeColor = Color.parseColor("#2196F3");
        int inactiveColor = Color.parseColor("#CBD5E1");

        if (currentStep == 1) {
            setActive(tv1, c1, "1", activeColor);
            setInactive(tv2, c2, "2", inactiveColor);
            setInactive(tv3, c3, "3", inactiveColor);
            setInactive(tv4, c4, "4", inactiveColor);
        } else if (currentStep == 2) {
            setCompleted(tv1, c1, activeColor);
            setActive(tv2, c2, "2", activeColor);
            setInactive(tv3, c3, "3", inactiveColor);
            setInactive(tv4, c4, "4", inactiveColor);
        } else if (currentStep == 3) {
            setCompleted(tv1, c1, activeColor);
            setCompleted(tv2, c2, activeColor);
            setActive(tv3, c3, "3", activeColor);
            setInactive(tv4, c4, "4", inactiveColor);
        } else if (currentStep == 4) {
            setCompleted(tv1, c1, activeColor);
            setCompleted(tv2, c2, activeColor);
            setCompleted(tv3, c3, activeColor);
            setActive(tv4, c4, "4", activeColor);
        }
    }

    private static void setActive(TextView tv, View card, String text, int activeColor) {
        if (tv != null) {
            tv.setText(text);
            tv.setTextColor(Color.WHITE);
        }

        if (card != null) {
            card.setBackgroundColor(activeColor);
        }
    }

    private static void setInactive(TextView tv, View card, String text, int inactiveColor) {
        if (tv != null) {
            tv.setText(text);
            tv.setTextColor(Color.parseColor("#64748B"));
        }

        if (card != null) {
            card.setBackgroundColor(inactiveColor);
        }
    }

    private static void setCompleted(TextView tv, View card, int activeColor) {
        if (tv != null) {
            tv.setText("✓");
            tv.setTextColor(Color.WHITE);
        }

        if (card != null) {
            card.setBackgroundColor(activeColor);
        }
    }
}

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
        int activeTextColor = Color.parseColor("#2196F3");
        int inactiveTextColor = Color.parseColor("#94A3B8");

        resetStep(tv1, c1, lb1, "1", inactiveColor, inactiveTextColor);
        resetStep(tv2, c2, lb2, "2", inactiveColor, inactiveTextColor);
        resetStep(tv3, c3, lb3, "3", inactiveColor, inactiveTextColor);
        resetStep(tv4, c4, lb4, "4", inactiveColor, inactiveTextColor);

        setLineColor(l1, inactiveColor);
        setLineColor(l2, inactiveColor);
        setLineColor(l3, inactiveColor);

        if (currentStep == 1) {
            setActive(tv1, c1, lb1, "1", activeColor, activeTextColor);
        } else if (currentStep == 2) {
            setCompleted(tv1, c1, lb1, activeColor, activeTextColor);
            setActive(tv2, c2, lb2, "2", activeColor, activeTextColor);
            setLineColor(l1, activeColor);
        } else if (currentStep == 3) {
            setCompleted(tv1, c1, lb1, activeColor, activeTextColor);
            setCompleted(tv2, c2, lb2, activeColor, activeTextColor);
            setActive(tv3, c3, lb3, "3", activeColor, activeTextColor);
            setLineColor(l1, activeColor);
            setLineColor(l2, activeColor);
        } else if (currentStep == 4) {
            setCompleted(tv1, c1, lb1, activeColor, activeTextColor);
            setCompleted(tv2, c2, lb2, activeColor, activeTextColor);
            setCompleted(tv3, c3, lb3, activeColor, activeTextColor);
            setActive(tv4, c4, lb4, "4", activeColor, activeTextColor);
            setLineColor(l1, activeColor);
            setLineColor(l2, activeColor);
            setLineColor(l3, activeColor);
        }
    }

    private static void resetStep(TextView tv, View card, TextView label, String num, int inactiveColor, int inactiveTextColor) {
        if (tv != null) {
            tv.setText(num);
            tv.setTextColor(inactiveTextColor);
        }

        if (card != null) {
            card.setBackgroundColor(inactiveColor);
        }

        if (label != null) {
            label.setTextColor(inactiveTextColor);
        }
    }

    private static void setActive(TextView tv, View card, TextView label, String text, int activeColor, int activeTextColor) {
        if (tv != null) {
            tv.setText(text);
            tv.setTextColor(Color.WHITE);
        }

        if (card != null) {
            card.setBackgroundColor(activeColor);
        }

        if (label != null) {
            label.setTextColor(activeTextColor);
        }
    }

    private static void setCompleted(TextView tv, View card, TextView label, int activeColor, int activeTextColor) {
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

    private static void setLineColor(View line, int color) {
        if (line != null) {
            line.setBackgroundColor(color);
        }
    }
}

package com.example.aquatech;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

public class ServiceRequestStepUiManager {

    public static void updateStepUI(
            int currentStep,
            TextView tv1,
            View c1,
            TextView lb1,
            TextView tv2,
            View c2,
            TextView lb2,
            TextView tv3,
            View c3,
            TextView lb3,
            TextView tv4,
            View c4,
            TextView lb4,
            View l1,
            View l2,
            View l3
    ) {
        int activeColor = Color.parseColor("#2196F3");
        int inactiveColor = Color.parseColor("#CBD5E1");

        ServiceRequestStepSetup.updateStepIndicators(
                currentStep,
                tv1,
                c1,
                lb1,
                tv2,
                c2,
                lb2,
                tv3,
                c3,
                lb3,
                tv4,
                c4,
                lb4
        );

        if (currentStep > 1) {
            setLineColor(l1, activeColor);
        } else {
            setLineColor(l1, inactiveColor);
        }

        if (currentStep > 2) {
            setLineColor(l2, activeColor);
        } else {
            setLineColor(l2, inactiveColor);
        }

        if (currentStep > 3) {
            setLineColor(l3, activeColor);
        } else {
            setLineColor(l3, inactiveColor);
        }
    }

    private static void setLineColor(View line, int color) {
        if (line != null) {
            line.setBackgroundColor(color);
        }
    }
}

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

        setLineColorAnimated(
                l1,
                currentStep > 1,
                ServiceRequestStepSetup.COLOR_ACTIVE,
                ServiceRequestStepSetup.COLOR_INACTIVE_CARD
        );
        setLineColorAnimated(
                l2,
                currentStep > 2,
                ServiceRequestStepSetup.COLOR_ACTIVE,
                ServiceRequestStepSetup.COLOR_INACTIVE_CARD
        );
        setLineColorAnimated(
                l3,
                currentStep > 3,
                ServiceRequestStepSetup.COLOR_ACTIVE,
                ServiceRequestStepSetup.COLOR_INACTIVE_CARD
        );
    }

    private static void setLineColorAnimated(View line, boolean isActive, int activeColor, int inactiveColor) {
        if (line != null) {
            int targetColor = isActive ? activeColor : inactiveColor;
            int currentColor = isActive ? inactiveColor : activeColor;
            ServiceRequestStepAnimator.animateLineColor(line, currentColor, targetColor);
        }
    }
}

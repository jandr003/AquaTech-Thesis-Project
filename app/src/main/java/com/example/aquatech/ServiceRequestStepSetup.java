package com.example.aquatech;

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
        if (tv1 != null) {
            tv1.setText(currentStep > 1 ? "✓" : "1");
        }

        if (tv2 != null) {
            tv2.setText(currentStep > 2 ? "✓" : "2");
        }

        if (tv3 != null) {
            tv3.setText(currentStep > 3 ? "✓" : "3");
        }

        if (tv4 != null) {
            tv4.setText("4");
        }
    }
}

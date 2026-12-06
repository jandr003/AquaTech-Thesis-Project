package com.example.aquatech;

import android.view.View;

public class ServiceRequestPurchaseTypeHandler {

    public interface OnPurchaseTypeSelectedListener {
        void onSelected(String selectedType);
    }

    public static void setupPurchaseTypeButtons(
            View btnSubscription,
            View btnOutright,
            View btnOccular,
            OnPurchaseTypeSelectedListener listener
    ) {
        View.OnClickListener clickListener = v -> {
            if (btnSubscription != null) {
                btnSubscription.setSelected(v == btnSubscription);
            }

            if (btnOutright != null) {
                btnOutright.setSelected(v == btnOutright);
            }

            if (btnOccular != null) {
                btnOccular.setSelected(v == btnOccular);
            }

            if (listener != null && v != null) {
                if (v == btnSubscription) {
                    listener.onSelected("SUBSCRIPTION");
                } else if (v == btnOutright) {
                    listener.onSelected("OUTRIGHT");
                } else if (v == btnOccular) {
                    listener.onSelected("OCCULAR");
                }
            }
        };

        if (btnSubscription != null) {
            btnSubscription.setOnClickListener(clickListener);
            btnSubscription.setSelected(true);
        }

        if (btnOutright != null) {
            btnOutright.setOnClickListener(clickListener);
        }

        if (btnOccular != null) {
            btnOccular.setOnClickListener(clickListener);
        }
    }
}

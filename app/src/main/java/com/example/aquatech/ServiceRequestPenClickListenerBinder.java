package com.example.aquatech;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

public class ServiceRequestPenClickListenerBinder {

    public interface OnPen2ClickListener {
        void onPen2Clicked();
    }

    public static void bindEditPenListeners(
            Activity activity,
            View pen1,
            View pen2,
            EditText etCustomerNumber,
            OnPen2ClickListener pen2Listener
    ) {
        if (activity == null) {
            return;
        }

        if (pen1 != null) {
            pen1.setOnClickListener(v -> {
                if (etCustomerNumber != null) {
                    etCustomerNumber.requestFocus();
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(etCustomerNumber, 0);
                    }
                }
            });
        }

        if (pen2 != null && pen2Listener != null) {
            pen2.setOnClickListener(v -> pen2Listener.onPen2Clicked());
        }
    }
}

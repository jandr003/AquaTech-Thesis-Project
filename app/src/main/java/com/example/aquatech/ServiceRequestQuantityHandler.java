package com.example.aquatech;

import android.widget.TextView;

public class ServiceRequestQuantityHandler {

    public static int incrementQty(int currentQty, TextView tvDisplay) {
        int newQty = Math.min(currentQty + 1, 99);
        if (tvDisplay != null) {
            tvDisplay.setText(String.valueOf(newQty));
        }
        return newQty;
    }

    public static int decrementQty(int currentQty, TextView tvDisplay) {
        int newQty = Math.max(currentQty - 1, 0);
        if (tvDisplay != null) {
            tvDisplay.setText(String.valueOf(newQty));
        }
        return newQty;
    }
}

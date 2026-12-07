package com.example.aquatech;

import android.widget.TextView;

public class ServiceRequestQuantityHandler {

    public static int incrementQty(int currentQty, TextView tvDisplay) {
        int val = Math.min(currentQty + 1, 99);
        if (tvDisplay != null) {
            tvDisplay.setText(String.valueOf(val));
        }
        return val;
    }

    public static int decrementQty(int currentQty, TextView tvDisplay) {
        int val = Math.max(currentQty - 1, 0);
        if (tvDisplay != null) {
            tvDisplay.setText(String.valueOf(val));
        }
        return val;
    }
}

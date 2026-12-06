package com.example.aquatech;

import android.widget.TextView;

public class ServiceRequestQuantityHandler {

    public static int incrementQty(int currentQty, TextView tvDisplay) {
        return increment(currentQty, tvDisplay);
    }

    public static int decrementQty(int currentQty, TextView tvDisplay) {
        return decrement(currentQty, tvDisplay);
    }

    public static int increment(int qty, TextView tv) {
        int val = Math.min(qty + 1, 99);
        if (tv != null) {
            tv.setText(String.valueOf(val));
        }
        return val;
    }

    public static int decrement(int qty, TextView tv) {
        int val = Math.max(qty - 1, 0);
        if (tv != null) {
            tv.setText(String.valueOf(val));
        }
        return val;
    }
}

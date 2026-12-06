package com.example.aquatech;

import android.view.View;
import android.widget.TextView;

public class ServiceRequestQuantityBinder {

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    public static int bindQuantityButtons(
            View btnPlus, View btnMinus, TextView tvDisplay,
            int currentQty, int maxQty,
            OnQuantityChangeListener listener
    ) {
        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                int newQty = Math.min(currentQty + 1, maxQty);
                if (tvDisplay != null) {
                    tvDisplay.setText(String.valueOf(newQty));
                }
                if (listener != null) {
                    listener.onQuantityChanged();
                }
            });
        }

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                int newQty = Math.max(currentQty - 1, 0);
                if (tvDisplay != null) {
                    tvDisplay.setText(String.valueOf(newQty));
                }
                if (listener != null) {
                    listener.onQuantityChanged();
                }
            });
        }

        return currentQty;
    }
}

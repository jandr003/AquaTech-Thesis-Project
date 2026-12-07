package com.example.aquatech;

import android.view.View;

import com.google.android.material.card.MaterialCardView;

public class ServiceRequestPaymentClickListenerBinder {

    public interface OnPaymentMethodSelectedListener {
        void onPaymentSelected(String method);
    }

    public static void bindPaymentCardListeners(
            MaterialCardView cardGCash,
            MaterialCardView cardMaya,
            MaterialCardView cardBank,
            MaterialCardView cardCOD,
            OnPaymentMethodSelectedListener listener
    ) {
        if (listener == null) {
            return;
        }

        View.OnClickListener clickListener = v -> {
            String method = "COD";
            int id = v.getId();
            if (id == R.id.cardGCash || id == R.id.rbGCash) {
                method = "GCash";
            } else if (id == R.id.cardMaya || id == R.id.rbMaya) {
                method = "Maya";
            } else if (id == R.id.cardBank || id == R.id.rbBank) {
                method = "Bank Transfer";
            }

            listener.onPaymentSelected(method);
        };

        if (cardGCash != null) {
            cardGCash.setOnClickListener(clickListener);
        }

        if (cardMaya != null) {
            cardMaya.setOnClickListener(clickListener);
        }

        if (cardBank != null) {
            cardBank.setOnClickListener(clickListener);
        }

        if (cardCOD != null) {
            cardCOD.setOnClickListener(clickListener);
        }
    }
}

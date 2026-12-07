package com.example.aquatech;

import android.graphics.Color;
import android.view.View;
import android.widget.RadioButton;

import com.google.android.material.card.MaterialCardView;

public class ServiceRequestPaymentSelector {

    public static void selectPaymentMethod(
            String selectedMethod,
            RadioButton rbCOD,
            RadioButton rbGCash,
            RadioButton rbMaya,
            RadioButton rbBank,
            MaterialCardView cardCOD,
            MaterialCardView cardGCash,
            MaterialCardView cardMaya,
            MaterialCardView cardBank,
            View bankDetailsContainer
    ) {
        if (rbCOD != null) {
            rbCOD.setChecked("COD".equalsIgnoreCase(selectedMethod));
        }

        if (rbGCash != null) {
            rbGCash.setChecked("GCash".equalsIgnoreCase(selectedMethod));
        }

        if (rbMaya != null) {
            rbMaya.setChecked("Maya".equalsIgnoreCase(selectedMethod));
        }

        if (rbBank != null) {
            rbBank.setChecked("Bank Transfer".equalsIgnoreCase(selectedMethod));
        }

        updateCardStyle(cardCOD, "COD".equalsIgnoreCase(selectedMethod));
        updateCardStyle(cardGCash, "GCash".equalsIgnoreCase(selectedMethod));
        updateCardStyle(cardMaya, "Maya".equalsIgnoreCase(selectedMethod));
        updateCardStyle(cardBank, "Bank Transfer".equalsIgnoreCase(selectedMethod));

        if (bankDetailsContainer != null) {
            if ("Bank Transfer".equalsIgnoreCase(selectedMethod)) {
                bankDetailsContainer.setVisibility(View.VISIBLE);
            } else {
                bankDetailsContainer.setVisibility(View.GONE);
            }
        }
    }

    private static void updateCardStyle(MaterialCardView card, boolean isSelected) {
        if (card == null) {
            return;
        }

        if (isSelected) {
            card.setStrokeColor(Color.parseColor("#2196F3"));
            card.setStrokeWidth(4);
        } else {
            card.setStrokeColor(Color.parseColor("#E2E8F0"));
            card.setStrokeWidth(2);
        }
    }
}

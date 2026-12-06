package com.example.aquatech;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

public class ServiceRequestViewsInitializer {

    public static void setupBankSpinner(Activity activity, Spinner bankSpinner) {
        if (activity == null || bankSpinner == null) {
            return;
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                activity,
                R.array.bank_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bankSpinner.setAdapter(adapter);
    }

    public static void setupPurchaseTypeSpinner(Activity activity, Spinner purchaseSpinner) {
        if (activity == null || purchaseSpinner == null) {
            return;
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                activity,
                R.array.purchase_type_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        purchaseSpinner.setAdapter(adapter);
    }
}

package com.example.aquatech;

import android.widget.TextView;

public class ServiceRequestPaymentHandler {

    public static String getAccountNumByBankName(String selectedBank) {
        if (selectedBank == null) {
            return "0000 0000 0000";
        }

        if (selectedBank.contains("BPI")) {
            return "1234 5678 90";
        }

        if (selectedBank.contains("BDO")) {
            return "0012 3456 7890";
        }

        if (selectedBank.contains("Metrobank")) {
            return "987 654 321";
        }

        if (selectedBank.contains("Unionbank")) {
            return "1094 1234 5678";
        }

        return "0000 0000 0000";
    }

    public static void updateBankAccNum(TextView tvBankAccNum, String selectedBank) {
        if (tvBankAccNum != null) {
            tvBankAccNum.setText(getAccountNumByBankName(selectedBank));
        }
    }
}

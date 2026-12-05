package com.example.aquatech;

import java.util.Calendar;

public class ServiceRequestTimeValidator {

    public static boolean isValidServiceTime(int hourOfDay, int minute) {
        if (hourOfDay < 8) {
            return false;
        }

        if (hourOfDay > 17) {
            return false;
        }

        if (hourOfDay == 17 && minute > 0) {
            return false;
        }

        return true;
    }

    public static boolean isPastTimeToday(int hourOfDay, int minute) {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMin = now.get(Calendar.MINUTE);

        if (hourOfDay < currentHour) {
            return true;
        }

        if (hourOfDay == currentHour && minute <= currentMin) {
            return true;
        }

        return false;
    }
}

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

    public static boolean isOutsideOfficeHours(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            return true;
        }

        if (timeStr.equalsIgnoreCase("To be confirmed")) {
            return false;
        }

        if (timeStr.equals("---")) {
            return true;
        }

        Calendar cal = Calendar.getInstance();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        if (dayOfWeek == Calendar.SUNDAY) {
            return true;
        }

        try {
            String[] parts = timeStr.split("[: ]");
            int hour = Integer.parseInt(parts[0]);
            int min = Integer.parseInt(parts[1]);
            String amPm = parts[2];

            int militaryHour = hour;
            if (amPm.equalsIgnoreCase("PM") && hour != 12) {
                militaryHour += 12;
            }
            if (amPm.equalsIgnoreCase("AM") && hour == 12) {
                militaryHour = 0;
            }

            return !isValidServiceTime(militaryHour, min);
        } catch (Exception e) {
            return true;
        }
    }
}

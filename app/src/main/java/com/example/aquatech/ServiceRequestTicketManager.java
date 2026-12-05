package com.example.aquatech;

import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

public class ServiceRequestTicketManager {

    public static String generateTicketId() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int randomSequence = new Random().nextInt(99999) + 1;
        return "#ASC" + currentYear + "-" + String.format(Locale.getDefault(), "%05d", randomSequence);
    }
}

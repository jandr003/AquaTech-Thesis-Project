package com.example.aquatech;

import android.content.Context;
import java.util.Calendar;

public class CopyrightYearManager {

    public static int getCurrentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    public static String getCopyrightNotice(Context context) {
        int year = getCurrentYear();
        if (context == null) {
            return "© " + year + " Aqua SmartGuard Corp. All Rights Reserved.";
        }
        return context.getString(R.string.pdf_copyright_notice, year);
    }
}

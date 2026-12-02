package com.example.aquatech;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

public class LanguageHelper {

    public static Context applyLanguage(Context context) {
        if (context == null) {
            return null;
        }

        SharedPreferences prefs = context.getSharedPreferences("AquaTechPrefs", Context.MODE_PRIVATE);
        String langCode = prefs.getString("app_language", "en");

        Locale locale;
        if ("fil".equalsIgnoreCase(langCode) || "taglish".equalsIgnoreCase(langCode)) {
            locale = new Locale("fil");
        } else {
            locale = Locale.ENGLISH;
        }

        Locale.setDefault(locale);
        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);

        return context.createConfigurationContext(config);
    }
}

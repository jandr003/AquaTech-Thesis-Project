package com.example.aquatech;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

public class FontSizeHelper {

    public static Context applyFontSize(Context context) {
        if (context == null) {
            return null;
        }

        SharedPreferences prefs = context.getSharedPreferences("AquaTechPrefs", Context.MODE_PRIVATE);
        float scaleSetting = prefs.getFloat("display_font_size", 1.0f);

        float fontScale = 1.0f;
        if (scaleSetting == 0.0f) {
            fontScale = 0.85f;
        } else if (scaleSetting == 2.0f) {
            fontScale = 1.15f;
        } else {
            fontScale = 1.0f;
        }

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.fontScale = fontScale;

        return context.createConfigurationContext(config);
    }
}

package com.example.aquatech;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class DisplaySettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private Slider sliderFont;
    private SwitchMaterial swSerial, swTicket, swDistance;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context langContext = LanguageHelper.applyLanguage(newBase);
        super.attachBaseContext(FontSizeHelper.applyFontSize(langContext != null ? langContext : newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_settings);

        prefs = getSharedPreferences("AquaTechPrefs", MODE_PRIVATE);

        setupStatusBar();
        initializeViews();
        loadSavedPreferences();
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
            window.setStatusBarColor(Color.TRANSPARENT);
        }
    }

    private void initializeViews() {
        View btnBack = findViewById(R.id.btnBackDisplaySettings);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        sliderFont = findViewById(R.id.sliderFontSize);
        swSerial = findViewById(R.id.switchShowSerial);
        swTicket = findViewById(R.id.switchTicketID);
        swDistance = findViewById(R.id.switchTechDistance);

        View btnSave = findViewById(R.id.btnSaveDisplaySettings);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                savePreferences();
            });
        }
    }

    private void loadSavedPreferences() {
        if (sliderFont != null && prefs != null) {
            sliderFont.setValue(prefs.getFloat("display_font_size", 1.0f));
        }

        if (swSerial != null && prefs != null) {
            swSerial.setChecked(prefs.getBoolean("display_show_serial", true));
        }

        if (swTicket != null && prefs != null) {
            swTicket.setChecked(prefs.getBoolean("display_show_ticket", true));
        }

        if (swDistance != null && prefs != null) {
            swDistance.setChecked(prefs.getBoolean("display_show_distance", true));
        }
    }

    private void savePreferences() {
        if (prefs != null) {
            prefs.edit()
                    .putFloat("display_font_size", sliderFont != null ? sliderFont.getValue() : 1.0f)
                    .putBoolean("display_show_serial", swSerial != null && swSerial.isChecked())
                    .putBoolean("display_show_ticket", swTicket != null && swTicket.isChecked())
                    .putBoolean("display_show_distance", swDistance != null && swDistance.isChecked())
                    .apply();
        }

        Toast.makeText(this, "Display settings saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}

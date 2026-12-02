package com.example.aquatech;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LanguageSettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private ImageView checkEnglish, checkTaglish, checkFilipino;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context langContext = LanguageHelper.applyLanguage(newBase);
        super.attachBaseContext(FontSizeHelper.applyFontSize(langContext != null ? langContext : newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_settings);

        prefs = getSharedPreferences("AquaTechPrefs", MODE_PRIVATE);

        setupStatusBar();
        initializeViews();
        setupClickListeners();
        loadSavedLanguage();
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
        View btnBack = findViewById(R.id.btnBackLangSettings);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                finish();
            });
        }

        checkEnglish = findViewById(R.id.checkEnglish);
        checkTaglish = findViewById(R.id.checkTaglish);
        checkFilipino = findViewById(R.id.checkFilipino);
    }

    private void setupClickListeners() {
        View btnEng = findViewById(R.id.btnLangEnglish);
        if (btnEng != null) {
            btnEng.setOnClickListener(v -> {
                selectLanguage("en", "English (US)");
            });
        }

        View btnTag = findViewById(R.id.btnLangTaglish);
        if (btnTag != null) {
            btnTag.setOnClickListener(v -> {
                selectLanguage("taglish", "Taglish");
            });
        }

        View btnFil = findViewById(R.id.btnLangFilipino);
        if (btnFil != null) {
            btnFil.setOnClickListener(v -> {
                selectLanguage("fil", "Filipino (Tagalog)");
            });
        }
    }

    private void selectLanguage(String langCode, String langName) {
        if (prefs != null) {
            prefs.edit().putString("app_language", langCode).apply();
        }

        if (checkEnglish != null) {
            if ("en".equalsIgnoreCase(langCode)) {
                checkEnglish.setVisibility(View.VISIBLE);
            } else {
                checkEnglish.setVisibility(View.GONE);
            }
        }

        if (checkTaglish != null) {
            if ("taglish".equalsIgnoreCase(langCode)) {
                checkTaglish.setVisibility(View.VISIBLE);
            } else {
                checkTaglish.setVisibility(View.GONE);
            }
        }

        if (checkFilipino != null) {
            if ("fil".equalsIgnoreCase(langCode)) {
                checkFilipino.setVisibility(View.VISIBLE);
            } else {
                checkFilipino.setVisibility(View.GONE);
            }
        }

        Toast.makeText(this, "App language set to " + langName, Toast.LENGTH_SHORT).show();
    }

    private void loadSavedLanguage() {
        String savedLang = "en";
        if (prefs != null) {
            savedLang = prefs.getString("app_language", "en");
        }

        if (checkEnglish != null) {
            if ("en".equalsIgnoreCase(savedLang)) {
                checkEnglish.setVisibility(View.VISIBLE);
            } else {
                checkEnglish.setVisibility(View.GONE);
            }
        }

        if (checkTaglish != null) {
            if ("taglish".equalsIgnoreCase(savedLang)) {
                checkTaglish.setVisibility(View.VISIBLE);
            } else {
                checkTaglish.setVisibility(View.GONE);
            }
        }

        if (checkFilipino != null) {
            if ("fil".equalsIgnoreCase(savedLang)) {
                checkFilipino.setVisibility(View.VISIBLE);
            } else {
                checkFilipino.setVisibility(View.GONE);
            }
        }
    }
}

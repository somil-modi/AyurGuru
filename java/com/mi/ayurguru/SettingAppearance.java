package com.mi.ayurguru;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingAppearance extends AppCompatActivity {

    private RadioGroup radioGroup;
    private RadioButton rbSystem, rbLight, rbDark;
    private ImageView btnBack;
    private SharedPreferences sharedPreferences;

    // Constants for SharedPrefs
    private static final String PREFS_NAME = "AppSettingPrefs";
    private static final String KEY_THEME = "SelectedTheme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_appearance);

        // Initialize Views
        radioGroup = findViewById(R.id.radioGroupTheme);
        rbSystem = findViewById(R.id.rbSystem);
        rbLight = findViewById(R.id.rbLight);
        rbDark = findViewById(R.id.rbDark);
        btnBack = findViewById(R.id.btnBack);

        // Initialize Preferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Load saved state to check the correct button
        int savedTheme = sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        checkCurrentTheme(savedTheme);

        // Listener for changes
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int mode;
            if (checkedId == R.id.rbLight) {
                mode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.rbDark) {
                mode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }

            // 1. Save preference
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt(KEY_THEME, mode);
            editor.apply();

            // 2. Apply theme immediately
            AppCompatDelegate.setDefaultNightMode(mode);
        });

        // Back Button Logic
        btnBack.setOnClickListener(v -> finish());
    }

    private void checkCurrentTheme(int mode) {
        if (mode == AppCompatDelegate.MODE_NIGHT_NO) {
            rbLight.setChecked(true);
        } else if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            rbDark.setChecked(true);
        } else {
            rbSystem.setChecked(true);
        }
    }
}
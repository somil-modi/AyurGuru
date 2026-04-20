package com.mi.ayurguru;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Toast;

public class SettingNotification extends AppCompatActivity {

    ImageView btnBack;
    SwitchCompat switchPauseAll, switchDailyTips, switchWatering, switchNews;

    // Name for saving data
    private static final String PREFS_NAME = "NotificationPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_notification);

        // 1. Initialize Views
        btnBack = findViewById(R.id.btnBack);
        switchPauseAll = findViewById(R.id.switchPauseAll);
        switchDailyTips = findViewById(R.id.switchDailyTips);
        switchWatering = findViewById(R.id.switchWatering);
        switchNews = findViewById(R.id.switchNews);

        // 2. Load Saved States
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Use 'true' as default for notifications, 'false' for pause all
        switchPauseAll.setChecked(prefs.getBoolean("pause_all", false));
        switchDailyTips.setChecked(prefs.getBoolean("daily_tips", true));
        switchWatering.setChecked(prefs.getBoolean("watering", true));
        switchNews.setChecked(prefs.getBoolean("news", true));

        // 3. Handle Back Button
        btnBack.setOnClickListener(v -> finish());

        // 4. Handle Toggles & Save Data

        // Listener for 'Pause All'
        switchPauseAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean("pause_all", isChecked);
            editor.apply();

            if(isChecked) {
                // Optional: Visually disable other switches if Pause All is ON
                switchDailyTips.setEnabled(false);
                switchWatering.setEnabled(false);
                switchNews.setEnabled(false);
                Toast.makeText(this, "All notifications paused", Toast.LENGTH_SHORT).show();
            } else {
                switchDailyTips.setEnabled(true);
                switchWatering.setEnabled(true);
                switchNews.setEnabled(true);
            }
        });

        // Helper method to set listeners for the other switches
        setupSwitch(switchDailyTips, "daily_tips");
        setupSwitch(switchWatering, "watering");
        setupSwitch(switchNews, "news");
    }

    private void setupSwitch(SwitchCompat sw, String key) {
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(key, isChecked);
            editor.apply();
        });
    }
}
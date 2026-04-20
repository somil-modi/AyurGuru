package com.mi.ayurguru;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingReportBug extends AppCompatActivity {

    EditText etSubject, etDescription;
    Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_report_bug);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Report a Bug");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etSubject = findViewById(R.id.etSubject);
        etDescription = findViewById(R.id.etDescription);
        btnSubmit = findViewById(R.id.btnSubmitBug);

        btnSubmit.setOnClickListener(v -> sendBugReport());
    }

    private void sendBugReport() {
        String subject = etSubject.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (subject.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Gather device details automatically to help you fix bugs
        String deviceInfo = "\n\n--- Device Info ---\n" +
                "App: AyurGuru\n" +
                "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n" +
                "Android Version: " + Build.VERSION.RELEASE + "\n" +
                "SDK: " + Build.VERSION.SDK_INT;

        String fullBody = description + deviceInfo;

        // Open Email Intent
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:")); // only email apps should handle this
        intent.putExtra(Intent.EXTRA_EMAIL, new String[] { "support@reproindia.com" }); // CHANGE THIS EMAIL
        intent.putExtra(Intent.EXTRA_SUBJECT, "Bug Report: " + subject);
        intent.putExtra(Intent.EXTRA_TEXT, fullBody);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "No email app found.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
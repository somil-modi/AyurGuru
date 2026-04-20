package com.mi.ayurguru;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SettingPrivacySecurity extends AppCompatActivity {

    LinearLayout btnTerms, btnPrivacy, btnPassword, btnDelete;
    FirebaseAuth auth;
    FirebaseUser user;

    // TODO: Replace these with your actual links (Repro India website or Google Doc links)
    private final String TERMS_URL = "https://www.google.com/search?q=terms+placeholder";
    private final String PRIVACY_URL = "https://www.google.com/search?q=privacy+placeholder";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_privacy_security);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Privacy & Safety");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        btnTerms = findViewById(R.id.btnTermsConditions);
        btnPrivacy = findViewById(R.id.btnPrivacyPolicy);
        btnPassword = findViewById(R.id.btnChangePassword);
        btnDelete = findViewById(R.id.btnDeleteAccount);

        // --- Legal Section ---
        btnTerms.setOnClickListener(v -> openLegalPage("Terms & Conditions", TERMS_URL));
        btnPrivacy.setOnClickListener(v -> openLegalPage("Privacy Policy", PRIVACY_URL));

        // --- Security Section ---
        btnPassword.setOnClickListener(v -> handlePasswordReset());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    // Helper to open the WebView
    private void openLegalPage(String title, String url) {
        Intent intent = new Intent(this, LegalViewActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("url", url);
        startActivity(intent);
    }

    private void handlePasswordReset() {
        if (user != null && user.getEmail() != null) {
            auth.sendPasswordResetEmail(user.getEmail())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Reset email sent to " + user.getEmail(), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure? All your data will be permanently removed.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {
        if (user != null) {
            user.delete().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Account Deleted", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, Login.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Failed. Please log out and log in again.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
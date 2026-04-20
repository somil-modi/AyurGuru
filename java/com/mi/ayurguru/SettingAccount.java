package com.mi.ayurguru;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

import java.io.File;

public class SettingAccount extends AppCompatActivity {

    /* ---------- Views ---------- */
    private ImageView profileImage, btnBack;
    private TextInputEditText etName, etEmail;
    private Button btnSave;

    /* ---------- Firebase ---------- */
    private FirebaseAuth auth;
    private FirebaseUser user;

    /* ---------- Local Storage Logic (Must match Setting Fragment) ---------- */
    private static final String IMAGE_FLAG = "hasProfile";
    private String internalFileName;
    private String prefsName;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_account);

        // 1. Initialize Firebase
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        // 2. Bind Views
        profileImage = findViewById(R.id.accountProfileImage);
        btnBack = findViewById(R.id.btnBack);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSaveProfile);

        // 3. Setup Back Button
        btnBack.setOnClickListener(v -> finish());

        if (user != null) {
            // Setup File Paths for Image (Exact same logic as Fragment)
            String userId = user.getUid();
            internalFileName = "profile_" + userId + ".jpg";
            prefsName = "ProfilePrefs_" + userId;
            prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE);

            // Load Data
            loadStoredAvatar();
            loadFirebaseData();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish(); // Close if no user
        }

        // 4. Handle Save Button
        btnSave.setOnClickListener(v -> updateProfile());
    }

    private void loadFirebaseData() {
        if (user != null) {
            // Set Email (Read-only usually)
            etEmail.setText(user.getEmail());

            // Set Display Name if it exists
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                etName.setText(user.getDisplayName());
            }
        }
    }

    // Logic copied from your Setting Fragment to ensure consistency
    private void loadStoredAvatar() {
        if (!prefs.getBoolean(IMAGE_FLAG, false)) return;

        File file = new File(getFilesDir(), internalFileName);
        if (file.exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bmp != null) {
                profileImage.setImageBitmap(bmp);
            }
        }
    }

    private void updateProfile() {
        String newName = etName.getText().toString().trim();

        if (newName.isEmpty()) {
            etName.setError("Name is required");
            return;
        }

        // Create Firebase update request
        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(SettingAccount.this, "Profile Updated", Toast.LENGTH_SHORT).show();
                        // Optional: Close activity after save
                        // finish();
                    } else {
                        Toast.makeText(SettingAccount.this, "Update failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
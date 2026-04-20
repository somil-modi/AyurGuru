package com.mi.ayurguru;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingHealthCard extends AppCompatActivity {

    // UI Components
    private EditText etName, etAge, etHeight, etWeight, etDiseases, etEmergency;
    private Spinner spinnerBlood;
    private Button btnSave;

    // SharedPreferences for saving data
    private SharedPreferences prefs;
    private static final String PREFS_HEALTH = "HealthCardPrefs";

    // Keys for storing data
    private static final String KEY_NAME = "h_name";
    private static final String KEY_AGE = "h_age";
    private static final String KEY_BLOOD = "h_blood";
    private static final String KEY_HEIGHT = "h_height";
    private static final String KEY_WEIGHT = "h_weight";
    private static final String KEY_DISEASES = "h_diseases";
    private static final String KEY_EMERGENCY = "h_contact";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_health_card);

        // Initialize Views
        etName = findViewById(R.id.etHealthName);
        etAge = findViewById(R.id.etHealthAge);
        etHeight = findViewById(R.id.etHealthHeight);
        etWeight = findViewById(R.id.etHealthWeight);
        etDiseases = findViewById(R.id.etHealthDiseases);
        etEmergency = findViewById(R.id.etEmergencyContact);
        spinnerBlood = findViewById(R.id.spinnerBloodGroup);
        btnSave = findViewById(R.id.btnSaveHealthCard);

        // Setup Blood Group Spinner with a list
        String[] bloodGroups = {"Select", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups);
        spinnerBlood.setAdapter(adapter);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_HEALTH, Context.MODE_PRIVATE);

        // Load existing data if available
        loadHealthData(bloodGroups);

        // Save Button Logic
        btnSave.setOnClickListener(v -> saveHealthData());
    }

    private void saveHealthData() {
        String name = etName.getText().toString();
        String age = etAge.getText().toString();
        String height = etHeight.getText().toString();
        String weight = etWeight.getText().toString();
        String diseases = etDiseases.getText().toString();
        String emergency = etEmergency.getText().toString();
        String blood = spinnerBlood.getSelectedItem().toString();

        if (blood.equals("Select")) {
            Toast.makeText(this, "Please select a valid Blood Group", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_AGE, age);
        editor.putString(KEY_BLOOD, blood);
        editor.putString(KEY_HEIGHT, height);
        editor.putString(KEY_WEIGHT, weight);
        editor.putString(KEY_DISEASES, diseases);
        editor.putString(KEY_EMERGENCY, emergency);

        editor.apply(); // Writes data asynchronously

        Toast.makeText(this, "Health Card Updated Successfully!", Toast.LENGTH_SHORT).show();
        finish(); // Closes the activity and goes back to Settings
    }

    private void loadHealthData(String[] bloodGroups) {
        // Retrieve data from prefs, use empty string if nothing is found
        etName.setText(prefs.getString(KEY_NAME, ""));
        etAge.setText(prefs.getString(KEY_AGE, ""));
        etHeight.setText(prefs.getString(KEY_HEIGHT, ""));
        etWeight.setText(prefs.getString(KEY_WEIGHT, ""));
        etDiseases.setText(prefs.getString(KEY_DISEASES, ""));
        etEmergency.setText(prefs.getString(KEY_EMERGENCY, ""));

        // Set the spinner selection
        String savedBlood = prefs.getString(KEY_BLOOD, "Select");
        for (int i = 0; i < bloodGroups.length; i++) {
            if (bloodGroups[i].equals(savedBlood)) {
                spinnerBlood.setSelection(i);
                break;
            }
        }
    }
}
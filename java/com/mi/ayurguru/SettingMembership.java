package com.mi.ayurguru;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

public class SettingMembership extends AppCompatActivity {

    ImageView btnBack;
    Button btnUpgrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_membership);

        // Initialize Views
        btnBack = findViewById(R.id.btnBack);
        btnUpgrade = findViewById(R.id.btnUpgrade);

        // Handle Back Button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Closes this activity and goes back to Setting Fragment
                finish();
            }
        });

        // Handle Upgrade Button
        btnUpgrade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Here you would typically integrate a Payment Gateway
                // Like Razorpay, Stripe, or Google Play Billing

                Toast.makeText(SettingMembership.this,
                        "Redirecting to Payment Gateway...",
                        Toast.LENGTH_SHORT).show();

                // Example: Intent to Payment Activity
                // Intent intent = new Intent(SettingMembership.this, PaymentActivity.class);
                // startActivity(intent);
            }
        });
    }
}
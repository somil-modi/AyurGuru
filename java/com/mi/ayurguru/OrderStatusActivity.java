package com.mi.ayurguru;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class OrderStatusActivity extends AppCompatActivity {

    TextView txtOrderID, txtDeliveryAddress, txtOrderAmount;
    Button btnBackHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_status);

        txtOrderID = findViewById(R.id.txtOrderID);
        txtDeliveryAddress = findViewById(R.id.txtDeliveryAddress);
        txtOrderAmount = findViewById(R.id.txtOrderAmount);
        btnBackHome = findViewById(R.id.btnBackHome);

        String address = getIntent().getStringExtra("ADDRESS");
        String amount = getIntent().getStringExtra("AMOUNT");

        int randomID = new Random().nextInt(900000) + 100000;

        txtOrderID.setText("Order ID: #" + randomID);
        txtDeliveryAddress.setText(address);
        txtOrderAmount.setText(amount);

        btnBackHome.setOnClickListener(v -> {
            // NOTE: Ensure 'MainActivity' is the correct name of your home activity
            Intent intent = new Intent(OrderStatusActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
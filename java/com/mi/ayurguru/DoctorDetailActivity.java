package com.mi.ayurguru;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class DoctorDetailActivity extends AppCompatActivity {

    ImageView imgDoctor;
    TextView tvName, tvSpecialty, tvExp, tvAbout;
    Button btnBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_detail);

        // 1. Initialize Views
        imgDoctor = findViewById(R.id.detailDoctorImage);
        tvName = findViewById(R.id.detailDoctorName);
        tvSpecialty = findViewById(R.id.detailDoctorSpecialty);
        tvExp = findViewById(R.id.detailDoctorExp);
        tvAbout = findViewById(R.id.detailDoctorAbout);
        btnBook = findViewById(R.id.btnBookAppointment);

        // 2. Get Data passed from the Fragment
        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String specialty = intent.getStringExtra("specialty");
        String experience = intent.getStringExtra("experience");
        int imageId = intent.getIntExtra("image", R.drawable.ayurguru); // Default image

        // 3. Set Data to Views
        tvName.setText(name);
        tvSpecialty.setText(specialty);
        tvExp.setText(experience);
        imgDoctor.setImageResource(imageId);

        // You can also pass the "About" text dynamically if you want
        tvAbout.setText("Dr. " + name + " is a highly skilled Ayurvedic practitioner specializing in " + specialty + ".");

        // 4. Handle Booking Button Click
        btnBook.setOnClickListener(view -> {
            // Here you can open a Date/Time picker or save to database
            Toast.makeText(this, "Booking request sent for " + name, Toast.LENGTH_SHORT).show();

            // Example: Navigate to a confirmation page or payment page
            // Intent bookIntent = new Intent(DoctorDetailActivity.this, PaymentActivity.class);
            // startActivity(bookIntent);
        });
    }
}
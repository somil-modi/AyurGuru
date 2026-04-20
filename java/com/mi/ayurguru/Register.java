package com.mi.ayurguru;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;

public class Register extends AppCompatActivity {

    private TextInputEditText editTextEmail, editTextPassword;
    private Button buttonReg;
    private FirebaseAuth mAuth;
    private CheckBox checkBoxTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hideSystemUI();
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_register);

        // Firebase
        mAuth = FirebaseAuth.getInstance();

        // Views
        editTextEmail    = findViewById(R.id.email);
        editTextPassword = findViewById(R.id.password);
        buttonReg        = findViewById(R.id.btn_register);
        TextView textViewLogin = findViewById(R.id.loginNow);
        checkBoxTerms    = findViewById(R.id.checkbox_terms);

        // Disable register button until T&C accepted
        buttonReg.setEnabled(false);
        checkBoxTerms.setOnCheckedChangeListener((buttonView, isChecked) ->
                buttonReg.setEnabled(isChecked)
        );

        // Go to login screen
        textViewLogin.setOnClickListener(v -> {
            startActivity(new Intent(Register.this, Login.class));
            finish();
        });

        // Handle registration
        buttonReg.setOnClickListener(v -> attemptRegistration());
    }

    private void attemptRegistration() {
        String email    = String.valueOf(editTextEmail.getText()).trim();
        String password = String.valueOf(editTextPassword.getText()).trim();

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Enter Email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter Password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!checkBoxTerms.isChecked()) {
            Toast.makeText(this, "You must accept the Terms & Conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        sendVerificationEmail();
                    } else {
                        String errorMessage = "Authentication failed.";
                        try {
                            throw task.getException();
                        } catch (FirebaseAuthUserCollisionException e) {
                            errorMessage = "Email is already registered.";
                        } catch (Exception e) {
                            errorMessage = e.getMessage();
                        }
                        Toast.makeText(Register.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void sendVerificationEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        user.sendEmailVerification().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(Register.this,
                        "Verification email sent. Please verify before logging in.",
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(Register.this,
                        "Account created, but failed to send verification e-mail.",
                        Toast.LENGTH_LONG).show();
            }
            // Always sign-out so user must verify before first login
            mAuth.signOut();
            startActivity(new Intent(Register.this, Login.class));
            finish();
        });
    }

    // ---------- UI helpers ----------
    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
    }
}

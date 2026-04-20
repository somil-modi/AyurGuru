package com.mi.ayurguru;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Login extends AppCompatActivity {

    private TextInputEditText editTextEmail, editTextPassword;
    private Button buttonLogin;
    private FirebaseAuth mAuth;

    @Override
    public void onStart() {
        super.onStart();
        // Auto-login only if user is verified
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.isEmailVerified()) {
            enterApp();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        hideSystemUI();
        setContentView(R.layout.activity_login);

        mAuth           = FirebaseAuth.getInstance();
        editTextEmail   = findViewById(R.id.email);
        editTextPassword= findViewById(R.id.password);
        buttonLogin     = findViewById(R.id.btn_login);
        TextView forgotPassword = findViewById(R.id.forgotPassword);
        TextView textViewRegister = findViewById(R.id.registerNow);

        textViewRegister.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, Register.class));
            finish();
        });

        forgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        buttonLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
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

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null && user.isEmailVerified()) {
                            Toast.makeText(Login.this, "Login Successful!!", Toast.LENGTH_SHORT).show();
                            enterApp();
                        } else {
                            // Not verified: sign-out and notify
                            if (user != null) user.sendEmailVerification();
                            mAuth.signOut();
                            Toast.makeText(Login.this,
                                    "Please verify your email first. We’ve sent you a new link.",
                                    Toast.LENGTH_LONG).show();
                        }
                    } else {
                        handleLoginErrors(task.getException());
                    }
                });
    }

    private void handleLoginErrors(Exception e) {
        if (e == null) {
            Toast.makeText(this, "Authentication failed.", Toast.LENGTH_SHORT).show();
            return;
        }
        String error = e.getMessage();
        if (error == null) error = "Authentication failed.";

        if (error.contains("no user record")) {
            Toast.makeText(this, "No account found with this email.", Toast.LENGTH_LONG).show();
        } else if (error.contains("password is invalid")) {
            Toast.makeText(this, "Incorrect password.", Toast.LENGTH_LONG).show();
        } else if (error.contains("network error")) {
            Toast.makeText(this, "Network error. Please try again.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        }
    }

    private void enterApp() {
        startActivity(new Intent(Login.this, MainActivity.class));
        finish();
    }

    // ---------- Forgot-password ----------
    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");

        final EditText input = new EditText(this);
        input.setHint("Enter your registered email");
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        input.setPadding(50, 20, 50, 20);
        builder.setView(input);

        builder.setPositiveButton("Send Reset Link", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(Login.this, "Email is required!", Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(Login.this, "Reset link sent to your email", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(Login.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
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

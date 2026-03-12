package com.example.lab13;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        Button btnEmailLogin = findViewById(R.id.btnEmailLogin);
        Button btnPhoneLogin = findViewById(R.id.btnPhoneLogin);

        btnEmailLogin.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, EmailLoginActivity.class));
        });

        btnPhoneLogin.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, PhoneLoginActivity.class));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // If already logged in, redirect to HomeActivity
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToHome();
        }
    }

    private void goToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}


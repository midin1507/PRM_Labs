package com.example.lab13;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Home");
        }

        mAuth = FirebaseAuth.getInstance();

        TextView tvUserInfo = findViewById(R.id.tvUserInfo);
        Button btnLogout = findViewById(R.id.btnLogout);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            StringBuilder info = new StringBuilder();
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                info.append("Name: ").append(user.getDisplayName()).append("\n");
            }
            if (user.getEmail() != null) {
                info.append("Email: ").append(user.getEmail()).append("\n");
            }
            if (user.getPhoneNumber() != null) {
                info.append("Phone: ").append(user.getPhoneNumber()).append("\n");
            }
            info.append("UID: ").append(user.getUid());
            tvUserInfo.setText(info.toString());
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}


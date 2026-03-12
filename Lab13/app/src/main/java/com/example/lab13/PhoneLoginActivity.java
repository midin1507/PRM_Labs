package com.example.lab13;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class PhoneLoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    private TextInputEditText etPhoneNumber, etOtp;
    private Button btnSendOtp, btnVerifyOtp;
    private TextView tvOtpSentTo, tvResendOtp;
    private LinearLayout layoutPhoneInput, layoutOtpInput;
    private ProgressBar progressBar;

    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Phone Login");
        }

        mAuth = FirebaseAuth.getInstance();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etOtp = findViewById(R.id.etOtp);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        tvOtpSentTo = findViewById(R.id.tvOtpSentTo);
        tvResendOtp = findViewById(R.id.tvResendOtp);
        layoutPhoneInput = findViewById(R.id.layoutPhoneInput);
        layoutOtpInput = findViewById(R.id.layoutOtpInput);
        progressBar = findViewById(R.id.progressBar);

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
        tvResendOtp.setOnClickListener(v -> resendOtp());
    }

    private void sendOtp() {
        String phone = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
        if (TextUtils.isEmpty(phone)) {
            etPhoneNumber.setError("Phone number is required");
            etPhoneNumber.requestFocus();
            return;
        }
        if (!phone.startsWith("+")) {
            etPhoneNumber.setError("Include country code (e.g. +84912345678)");
            etPhoneNumber.requestFocus();
            return;
        }

        showLoading(true);
        startPhoneVerification(phone, null);
    }

    private void startPhoneVerification(String phoneNumber, PhoneAuthProvider.ForceResendingToken token) {
        PhoneAuthOptions.Builder builder = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        // Auto-verification (on some devices)
                        showLoading(false);
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        showLoading(false);
                        Toast.makeText(PhoneLoginActivity.this,
                                "Verification failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String vId,
                                          @NonNull PhoneAuthProvider.ForceResendingToken fToken) {
                        showLoading(false);
                        verificationId = vId;
                        resendToken = fToken;
                        tvOtpSentTo.setText("Code sent to " + phoneNumber);
                        layoutPhoneInput.setVisibility(View.GONE);
                        layoutOtpInput.setVisibility(View.VISIBLE);
                        Toast.makeText(PhoneLoginActivity.this, "OTP sent!", Toast.LENGTH_SHORT).show();
                    }
                });

        if (token != null) {
            builder.setForceResendingToken(token);
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build());
    }

    private void verifyOtp() {
        String otp = etOtp.getText() != null ? etOtp.getText().toString().trim() : "";
        if (TextUtils.isEmpty(otp) || otp.length() < 6) {
            etOtp.setError("Enter valid 6-digit OTP");
            etOtp.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(verificationId)) {
            Toast.makeText(this, "Please request OTP first", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential);
    }

    private void resendOtp() {
        String phone = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
        if (TextUtils.isEmpty(phone)) {
            layoutPhoneInput.setVisibility(View.VISIBLE);
            layoutOtpInput.setVisibility(View.GONE);
            return;
        }
        showLoading(true);
        startPhoneVerification(phone, resendToken);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Phone login successful!", Toast.LENGTH_SHORT).show();
                        goToHome();
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Sign in failed";
                        Toast.makeText(this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goToHome() {
        Intent intent = new Intent(PhoneLoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSendOtp.setEnabled(!show);
        btnVerifyOtp.setEnabled(!show);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}


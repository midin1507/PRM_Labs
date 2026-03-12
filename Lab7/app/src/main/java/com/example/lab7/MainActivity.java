package com.example.lab7;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String PERMISSION = Manifest.permission.ACCESS_FINE_LOCATION;

    // Views
    private MaterialButton btnRequestPermission;
    private MaterialButton btnOpenSettings;
    private MaterialCardView cardStatus;
    private TextView tvStatus;
    private ImageView ivStatusIcon;

    // Nav tabs
    private TextView tabLab1, tabLab2, tabLab3, tabLab4, tabLab5, tabLab6, tabLab7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupNavTabs();
        setupButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh status when returning from Settings
        refreshPermissionStatus();
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    private void initViews() {
        btnRequestPermission = findViewById(R.id.btnRequestPermission);
        btnOpenSettings      = findViewById(R.id.btnOpenSettings);
        cardStatus           = findViewById(R.id.cardStatus);
        tvStatus             = findViewById(R.id.tvStatus);
        ivStatusIcon         = findViewById(R.id.ivStatusIcon);

        tabLab1 = findViewById(R.id.tabLab1);
        tabLab2 = findViewById(R.id.tabLab2);
        tabLab3 = findViewById(R.id.tabLab3);
        tabLab4 = findViewById(R.id.tabLab4);
        tabLab5 = findViewById(R.id.tabLab5);
        tabLab6 = findViewById(R.id.tabLab6);
        tabLab7 = findViewById(R.id.tabLab7);

        // Mark Lab 7 as the active tab on startup
        setActiveTab(tabLab7);
    }

    // ── Nav Tabs ──────────────────────────────────────────────────────────────

    private void setupNavTabs() {
        // Lab 7 is the active tab (already styled in XML)
        // Other tabs just show a toast indicating navigation placeholder
        View.OnClickListener navListener = v -> {
            int id = v.getId();
            String labName = "";
            if (id == R.id.tabLab1) labName = "Lab 1";
            else if (id == R.id.tabLab2) labName = "Lab 2";
            else if (id == R.id.tabLab3) labName = "Lab 3";
            else if (id == R.id.tabLab4) labName = "Lab 4";
            else if (id == R.id.tabLab5) labName = "Lab 5";
            else if (id == R.id.tabLab6) labName = "Lab 6";
            else if (id == R.id.tabLab7) return; // already here

            // Update tab selection visuals
            setActiveTab((TextView) v);

            Toast.makeText(this, "Navigate to " + labName, Toast.LENGTH_SHORT).show();
        };

        tabLab1.setOnClickListener(navListener);
        tabLab2.setOnClickListener(navListener);
        tabLab3.setOnClickListener(navListener);
        tabLab4.setOnClickListener(navListener);
        tabLab5.setOnClickListener(navListener);
        tabLab6.setOnClickListener(navListener);
        tabLab7.setOnClickListener(navListener);
    }

    private void setActiveTab(TextView activeTab) {
        TextView[] tabs = {tabLab1, tabLab2, tabLab3, tabLab4, tabLab5, tabLab6, tabLab7};
        for (TextView tab : tabs) {
            tab.setTextColor(ContextCompat.getColor(this, R.color.nav_unselected));
            tab.setBackgroundResource(R.drawable.nav_tab_bg);
        }
        activeTab.setTextColor(ContextCompat.getColor(this, R.color.nav_active_text));
        activeTab.setBackgroundResource(R.drawable.nav_tab_bg_active);
    }

    // ── Buttons ───────────────────────────────────────────────────────────────

    private void setupButtons() {
        btnRequestPermission.setOnClickListener(v -> handleRequestPermission());
        btnOpenSettings.setOnClickListener(v -> openAppSettings());
    }

    private void handleRequestPermission() {
        if (isPermissionGranted()) {
            showStatus(true);
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{PERMISSION},
                    PERMISSION_REQUEST_CODE
            );
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    // ── Permission result ─────────────────────────────────────────────────────

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showStatus(true);
            } else {
                showStatus(false);

                // If user clicked "Don't ask again", guide them to Settings
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, PERMISSION)) {
                    Snackbar.make(
                            findViewById(R.id.main),
                            "Permission permanently denied. Open Settings to enable it.",
                            Snackbar.LENGTH_LONG
                    ).setAction("Settings", v -> openAppSettings())
                     .setActionTextColor(ContextCompat.getColor(this, R.color.granted_green))
                     .show();
                }
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean isPermissionGranted() {
        return ContextCompat.checkSelfPermission(this, PERMISSION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void refreshPermissionStatus() {
        if (cardStatus.getVisibility() == View.VISIBLE) {
            showStatus(isPermissionGranted());
        }
    }

    private void showStatus(boolean granted) {
        cardStatus.setVisibility(View.VISIBLE);
        if (granted) {
            tvStatus.setText(getString(R.string.permission_granted));
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.granted_green));
            ivStatusIcon.setImageResource(android.R.drawable.ic_dialog_info);
            ivStatusIcon.setColorFilter(
                    ContextCompat.getColor(this, R.color.granted_green));
            cardStatus.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.granted_bg));
            cardStatus.setStrokeColor(
                    ContextCompat.getColor(this, R.color.granted_border));
        } else {
            tvStatus.setText(getString(R.string.permission_denied));
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.denied_red));
            ivStatusIcon.setImageResource(android.R.drawable.ic_dialog_alert);
            ivStatusIcon.setColorFilter(
                    ContextCompat.getColor(this, R.color.denied_red));
            cardStatus.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.denied_bg));
            cardStatus.setStrokeColor(
                    ContextCompat.getColor(this, R.color.denied_border));
        }
    }
}
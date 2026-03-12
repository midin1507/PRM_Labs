package com.example.lab8;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Date;

public class Exercise3Activity extends AppCompatActivity {

    private static final String CHANNEL_ID = "lab8_channel_ex3";
    private static final String CHANNEL_NAME = "Lab8 Multiple Notifications";
    private static final int PERMISSION_REQUEST_CODE = 103;

    private int notificationCount = 0;
    private TextView tvCounter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise3);

        createNotificationChannel();
        requestNotificationPermission();

        tvCounter = findViewById(R.id.tvCounter);
        Button btnSend = findViewById(R.id.btnSendNotification);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnHome = findViewById(R.id.btnHome);

        btnSend.setOnClickListener(v -> sendNotification());

        btnPrev.setOnClickListener(v -> {
            startActivity(new Intent(this, Exercise2Activity.class));
            finish();
        });

        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Multiple notifications channel for Exercise 3");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void sendNotification() {
        notificationCount++;
        tvCounter.setText(String.valueOf(notificationCount));

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Title push notification")
                .setContentText("Message push notification")
                .setSmallIcon(R.drawable.ic_notification_custom)
                .setColor(ContextCompat.getColor(this, R.color.ex3_color))
                .setAutoCancel(true)
                .build();

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            // Unique ID per click → each tap creates a NEW notification in the tray
            notificationManager.notify(getNotificationId(), notification);
        }
    }

    /** Returns a unique int each call, using current timestamp */
    private int getNotificationId() {
        return (int) new Date().getTime();
    }
}

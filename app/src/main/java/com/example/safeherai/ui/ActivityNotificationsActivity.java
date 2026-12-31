package com.example.safeherai.ui;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ActivityNotificationsActivity extends AppCompatActivity {
    public static final String CHANNEL_ID = "safeher_safety_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_activity_notifications);

        createNotificationChannel();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_activity);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(ActivityNotificationsActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_community) {
                startActivity(new Intent(ActivityNotificationsActivity.this, CommunityActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_protect) {
                startActivity(new Intent(ActivityNotificationsActivity.this, ImageSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_activity) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(ActivityNotificationsActivity.this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "SafeHer Safety Alerts";
            String description = "Notifications for Emergency SOS, Image Protection, and Reuse Detection";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}

package com.doma_assist;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_settings);

        // Audio settings

        findViewById(R.id.buttonAudioSettings)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            AudioSettingsActivity.class
                    );

                    startActivity(intent);
                });

        // Notification settings

        findViewById(R.id.buttonNotifications)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            NotificationsActivity.class
                    );

                    startActivity(intent);
                });

        // Back navigation

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }
}
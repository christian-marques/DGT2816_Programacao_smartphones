package com.doma_assist;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Organiza o acesso às configurações de áudio e às simulações de notificações.
 */
public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_settings);


        findViewById(R.id.buttonAudioSettings)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            AudioSettingsActivity.class
                    );

                    startActivity(intent);
                });


        findViewById(R.id.buttonNotifications)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            NotificationsActivity.class
                    );

                    startActivity(intent);
                });


        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }
}
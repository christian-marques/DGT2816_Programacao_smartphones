package com.doma_assist;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        // Messages navigation
        Button buttonMessages = findViewById(R.id.buttonMessages);
        buttonMessages.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MessagesActivity.class
            );

            startActivity(intent);
        });

        // Instructions navigation
        Button buttonInstructions = findViewById(R.id.buttonInstructions);
        buttonInstructions.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    InstructionsActivity.class
            );

            startActivity(intent);
        });

        // Alerts navigation
        Button buttonAlerts = findViewById(R.id.buttonAlerts);
        buttonAlerts.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AlertsActivity.class
            );

            startActivity(intent);
        });

        //Config
        Button buttonSettings = findViewById(R.id.buttonSettings);
        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AudioSettingsActivity.class
            );

            startActivity(intent);
        });
    }
}
package com.doma_assist;

import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doma_assist.audio.AudioHelper;
import com.doma_assist.audio.AudioMonitor;


public class MainActivity extends AppCompatActivity {

    private AudioHelper audioHelper;
    private AudioMonitor audioMonitor;

    private TextView textSpeaker;
    private TextView textBluetooth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide the title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        // Initialize audio helper
        audioHelper = new AudioHelper(this);

        // Bind interface components
        textSpeaker = findViewById(R.id.textSpeaker);
        textBluetooth = findViewById(R.id.textBluetooth);

        // Initialize audio monitor
        audioMonitor = new AudioMonitor(
                this, this::updateAudioStatus);

        Button buttonBluetooth = findViewById(R.id.buttonBluetooth);
        buttonBluetooth.setOnClickListener(
                v -> openBluetoothSettings());
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Update current audio status
        updateAudioStatus();

        // Start monitoring audio devices
        audioMonitor.startMonitoring();
    }

    @Override
    protected void onStop() {

        // Stop monitoring audio devices
        audioMonitor.stopMonitoring();

        super.onStop();
    }
    private void openBluetoothSettings() {

        Intent intent = new Intent(
                Settings.ACTION_BLUETOOTH_SETTINGS);

        intent.putExtra("EXTRA_CONNECTION_ONLY", true);

        intent.putExtra("EXTRA_CLOSE_ON_CONNECT", true);

        intent.putExtra(
                "android.bluetooth.devicepicker.extra.FILTER_TYPE", 1);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(
                    this,
                    R.string.bluetooth_settings_unavailable,
                    Toast.LENGTH_SHORT).show();
        }
    }
    private void updateAudioStatus() {

        boolean speakerAvailable =
                audioHelper.isSpeakerAvailable();

        boolean bluetoothConnected =
                audioHelper.isBluetoothHeadsetConnected();

        textSpeaker.setText(speakerAvailable
                ? R.string.speaker_available
                : R.string.speaker_unavailable);

        textBluetooth.setText(bluetoothConnected
                ? R.string.bluetooth_connected
                : R.string.bluetooth_disconnected);

        textSpeaker.setTextColor(getColor(speakerAvailable
                ? R.color.status_available
                : R.color.status_unavailable));

        textBluetooth.setTextColor(getColor(bluetoothConnected
                ? R.color.status_available
                : R.color.status_unavailable));
    }
}
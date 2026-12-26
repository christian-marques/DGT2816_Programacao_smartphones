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
import com.doma_assist.voice.SpeechHelper;


public class AudioSettingsActivity extends AppCompatActivity {

    private AudioHelper audioHelper;
    private AudioMonitor audioMonitor;
    private SpeechHelper speechHelper;

    private TextView textSpeaker;
    private TextView textBluetooth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide the title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_audio_settings);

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

        // Initialize speech engine
        speechHelper = new SpeechHelper(this);
        // Configure audio test button
        Button buttonTestAudio = findViewById(R.id.buttonTestAudio);
        buttonTestAudio.setOnClickListener(
                v -> testAudio());

        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());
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

    @Override
    protected void onDestroy() {

        if (speechHelper != null) {
            speechHelper.shutdown();
        }

        super.onDestroy();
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
    private void testAudio() {

        // Check available audio outputs
        if (!audioHelper.isSpeakerAvailable()
                && !audioHelper.isBluetoothHeadsetConnected()) {

            Toast.makeText(
                    this,
                    R.string.audio_output_unavailable,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Check speech engine availability
        if (!speechHelper.isReady()) {

            Toast.makeText(
                    this,
                    R.string.speech_unavailable,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Play test message
        boolean started = speechHelper.speak(
                getString(R.string.test_audio_message));

        if (!started) {
            Toast.makeText(
                    this,
                    R.string.speech_error,
                    Toast.LENGTH_SHORT).show();
        }
    }
}

package com.doma_assist;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doma_assist.audio.AudioHelper;
import com.doma_assist.voice.SpeechHelper;

public class MessagesActivity extends AppCompatActivity {

    private SpeechHelper speechHelper;
    private AudioHelper audioHelper;
    private TextView textMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_messages);

        audioHelper = new AudioHelper(this);
        speechHelper = new SpeechHelper(this);

        textMessage = findViewById(R.id.textMessage);

        // Message playback
        Button buttonListen = findViewById(R.id.buttonListen);
        buttonListen.setOnClickListener(v -> listenMessage());

        // Back navigation
        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());
    }

    private void listenMessage() {

        if (!audioHelper.isSpeakerAvailable()
                && !audioHelper.isBluetoothHeadsetConnected()) {

            Toast.makeText(
                    this,
                    R.string.audio_output_unavailable,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!speechHelper.isReady()) {

            Toast.makeText(
                    this,
                    R.string.speech_unavailable,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String message = textMessage.getText().toString();

        boolean started = speechHelper.speak(message);

        if (!started) {

            Toast.makeText(
                    this,
                    R.string.speech_error,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onStop() {

        if (speechHelper != null) {
            speechHelper.stop();
        }

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        if (speechHelper != null) {
            speechHelper.shutdown();
        }

        super.onDestroy();
    }
}
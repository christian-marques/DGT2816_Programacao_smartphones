package com.doma_assist;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.doma_assist.audio.AudioHelper;
import com.doma_assist.voice.SpeechHelper;
import com.doma_assist.voice.AutoPlaybackHelper;

public class InstructionsActivity extends AppCompatActivity {

    private SpeechHelper speechHelper;
    private AudioHelper audioHelper;
    private TextView textInstruction;
    private final AutoPlaybackHelper autoPlaybackHelper =
            new AutoPlaybackHelper();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_instructions);

        audioHelper = new AudioHelper(this);
        speechHelper = new SpeechHelper(this);

        textInstruction = findViewById(R.id.textInstruction);

        // Instruction playback
        Button buttonListen = findViewById(R.id.buttonListen);
        buttonListen.setOnClickListener(v -> listenInstruction());

        // Back navigation
        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());

        // Automatic voice playback
        if (getIntent().getBooleanExtra(
                MainActivity.EXTRA_AUTO_PLAY,
                false)) {

            getIntent().removeExtra(
                    MainActivity.EXTRA_AUTO_PLAY
            );

            autoPlaybackHelper.start(
                    speechHelper,
                    this::listenInstruction
            );
        }
    }

    private void listenInstruction() {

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

        String instruction = textInstruction.getText().toString();

        boolean started = speechHelper.speak(instruction);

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

        autoPlaybackHelper.cancel();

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
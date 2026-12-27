package com.doma_assist;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.SpeechRecognizer;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.doma_assist.audio.AudioHelper;
import com.doma_assist.voice.SpeechHelper;
import com.doma_assist.voice.VoiceRecognitionHelper;
import com.doma_assist.voice.VoiceCommandHelper;

/**
 * Apresenta o menu principal e coordena a navegação manual, os comandos de voz e as
 * respostas sonoras.
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_AUTO_PLAY =
            "com.doma_assist.AUTO_PLAY";

    private VoiceRecognitionHelper voiceRecognitionHelper;
    private SpeechHelper speechHelper;
    private AudioHelper audioHelper;

    private ImageButton buttonVoice;
    private boolean recognitionActive = false;

    // Retoma o reconhecimento somente após a autorização do usuário.

    private final ActivityResultLauncher<String> microphonePermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        if (granted) {
                            startVoiceRecognition();
                        } else {
                            showMessage(
                                    R.string.voice_permission_denied
                            );
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        audioHelper = new AudioHelper(this);
        speechHelper = new SpeechHelper(this);


        findViewById(R.id.buttonMessages)
                .setOnClickListener(v ->
                        openScreen(MessagesActivity.class, false));

        findViewById(R.id.buttonInstructions)
                .setOnClickListener(v ->
                        openScreen(InstructionsActivity.class, false));

        findViewById(R.id.buttonAlerts)
                .setOnClickListener(v ->
                        openScreen(AlertsActivity.class, false));

        findViewById(R.id.buttonSettings)
                .setOnClickListener(v ->
                        openScreen(SettingsActivity.class, false));


        buttonVoice = findViewById(R.id.buttonVoice);

        voiceRecognitionHelper = new VoiceRecognitionHelper(
                this,
                new VoiceRecognitionHelper.Callback() {

                    @Override
                    public void onListening() {

                        if (recognitionActive) {
                            showMessage(R.string.voice_listening);
                        }
                    }

                    @Override
                    public void onResult(String text) {

                        if (!recognitionActive) {
                            return;
                        }

                        resetVoiceButton();

                        Toast.makeText(
                                MainActivity.this,
                                getString(
                                        R.string.voice_recognized,
                                        text
                                ),
                                Toast.LENGTH_SHORT
                        ).show();

                        executeVoiceCommand(text);
                    }

                    @Override
                    public void onError(int errorCode) {

                        if (!recognitionActive) {
                            return;
                        }

                        resetVoiceButton();

                        if (errorCode == SpeechRecognizer.ERROR_NO_MATCH
                                || errorCode == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {

                            showMessage(R.string.voice_no_match);

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    getString(
                                            R.string.voice_error,
                                            errorCode
                                    ),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        buttonVoice.setOnClickListener(
                v -> requestMicrophoneAccess()
        );
    }


    private void requestMicrophoneAccess() {

        if (!voiceRecognitionHelper.isAvailable()) {

            showMessage(
                    R.string.voice_recognition_unavailable
            );

            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED) {

            startVoiceRecognition();

        } else {

            microphonePermission.launch(
                    Manifest.permission.RECORD_AUDIO
            );
        }
    }


    // Interrompe a síntese de voz antes de iniciar a captura do microfone.
    private void startVoiceRecognition() {

        if (recognitionActive) {
            return;
        }

        speechHelper.stop();

        recognitionActive = true;

        buttonVoice.setEnabled(false);
        buttonVoice.setAlpha(1.0f);

        buttonVoice.setImageResource(
                R.drawable.ic_audio_wave
        );

        buttonVoice.setContentDescription(
                getString(R.string.voice_listening)
        );

        try {

            if (!voiceRecognitionHelper.startListening()) {

                resetVoiceButton();
                showMessage(R.string.voice_start_error);
            }

        } catch (RuntimeException e) {

            voiceRecognitionHelper.destroy();

            resetVoiceButton();
            showMessage(R.string.voice_start_error);
        }
    }


    private void resetVoiceButton() {

        recognitionActive = false;

        buttonVoice.setEnabled(true);
        buttonVoice.setAlpha(1.0f);

        buttonVoice.setContentDescription(
                getString(R.string.voice_command)
        );

        buttonVoice.setImageResource(
                R.drawable.ic_microphone
        );
    }


    private void executeVoiceCommand(String text) {

        VoiceCommandHelper.Command command =
                VoiceCommandHelper.interpret(text);

        switch (command) {

            case MESSAGES:
                openScreen(MessagesActivity.class, true);
                break;

            case INSTRUCTIONS:
                openScreen(InstructionsActivity.class, true);
                break;

            case ALERTS:
                openScreen(AlertsActivity.class, true);
                break;

            case SETTINGS:
                openScreen(SettingsActivity.class, false);
                break;

            case TEST_AUDIO:
                speakResponse(R.string.test_audio_message);
                break;

            case HELP:
                speakResponse(R.string.voice_help);
                break;

            default:
                speakResponse(R.string.voice_unknown);
                break;
        }
    }


    // A reprodução automática é solicitada apenas na navegação que exige leitura imediata.
    private void openScreen(
            Class<?> activityClass,
            boolean autoPlay) {

        Intent intent = new Intent(
                this,
                activityClass
        );

        intent.putExtra(EXTRA_AUTO_PLAY, autoPlay);

        startActivity(intent);
    }


    private void speakResponse(int stringResource) {

        showMessage(stringResource);

        if (!audioHelper.isSpeakerAvailable()
                && !audioHelper.isBluetoothHeadsetConnected()) {

            showMessage(
                    R.string.audio_output_unavailable
            );

            return;
        }

        if (!speechHelper.isReady()) {

            showMessage(R.string.speech_unavailable);
            return;
        }

        if (!speechHelper.speak(
                getString(stringResource))) {

            showMessage(R.string.speech_error);
        }
    }

    private void showMessage(int stringResource) {

        Toast.makeText(
                this,
                stringResource,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onStop() {

        resetVoiceButton();

        if (voiceRecognitionHelper != null) {
            voiceRecognitionHelper.destroy();
        }

        if (speechHelper != null) {
            speechHelper.stop();
        }

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        if (voiceRecognitionHelper != null) {
            voiceRecognitionHelper.destroy();
        }

        if (speechHelper != null) {
            speechHelper.shutdown();
        }

        super.onDestroy();
    }
}
package com.doma_assist.voice;

import android.content.Context;
import android.media.AudioAttributes;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public class SpeechHelper {

    private TextToSpeech textToSpeech;
    private boolean ready = false;

    // Initialize text-to-speech engine
    public SpeechHelper(Context context) {

        textToSpeech = new TextToSpeech(
                context.getApplicationContext(), status -> {

            if (status == TextToSpeech.SUCCESS) {

                int result = textToSpeech.setLanguage(
                        Locale.forLanguageTag("pt-BR"));

                ready = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;

                if (ready) {

                    textToSpeech.setSpeechRate(0.9f);
                    textToSpeech.setPitch(1.0f);

                    textToSpeech.setAudioAttributes(
                            new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(
                                            AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build());
                }
            }
        });
    }

    // Checks if the speech engine is ready
    public boolean isReady() {
        return ready;
    }

    // Converts text into speech
    public boolean speak(String text) {

        if (!ready || textToSpeech == null) {
            return false;
        }

        return textToSpeech.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "DomaAssistSpeech") == TextToSpeech.SUCCESS;
    }

    // Stops speech playback
    public void stop() {

        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    // Releases engine resources
    public void shutdown() {

        ready = false;

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }
}
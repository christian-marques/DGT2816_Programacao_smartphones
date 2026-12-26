package com.doma_assist.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.util.ArrayList;

public class VoiceRecognitionHelper {

    private SpeechRecognizer speechRecognizer;
    private final Context context;
    private final Callback callback;
    private boolean listening = false;

    public interface Callback {

        void onListening();

        void onResult(String text);

        void onError(int errorCode);
    }

    public VoiceRecognitionHelper(
            Context context,
            Callback callback) {

        this.context = context;
        this.callback = callback;
    }

    public boolean isAvailable() {

        return SpeechRecognizer.isRecognitionAvailable(context);
    }

    private void initialize() {

        speechRecognizer =
                SpeechRecognizer.createSpeechRecognizer(context);

        speechRecognizer.setRecognitionListener(
                new RecognitionListener() {

                    @Override
                    public void onReadyForSpeech(Bundle params) {
                        callback.onListening();
                    }

                    @Override
                    public void onBeginningOfSpeech() {
                    }

                    @Override
                    public void onRmsChanged(float rmsdB) {
                    }

                    @Override
                    public void onBufferReceived(byte[] buffer) {
                    }

                    @Override
                    public void onEndOfSpeech() {
                    }

                    @Override
                    public void onError(int error) {

                        listening = false;
                        callback.onError(error);
                    }

                    @Override
                    public void onResults(Bundle results) {

                        listening = false;

                        ArrayList<String> matches =
                                results.getStringArrayList(
                                        SpeechRecognizer.RESULTS_RECOGNITION
                                );

                        if (matches != null && !matches.isEmpty()) {

                            callback.onResult(matches.get(0));

                        } else {

                            callback.onError(
                                    SpeechRecognizer.ERROR_NO_MATCH
                            );
                        }
                    }

                    @Override
                    public void onPartialResults(Bundle partialResults) {
                    }

                    @Override
                    public void onEvent(int eventType, Bundle params) {
                    }
                });
    }

    public boolean startListening() {

        if (!isAvailable() || listening) {
            return false;
        }

        if (speechRecognizer == null) {
            initialize();
        }

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "pt-BR"
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                1
        );

        listening = true;

        speechRecognizer.startListening(intent);

        return true;
    }

    public void cancel() {

        if (speechRecognizer != null) {
            speechRecognizer.cancel();
        }

        listening = false;
    }

    public void destroy() {

        if (speechRecognizer != null) {

            speechRecognizer.cancel();
            speechRecognizer.destroy();
            speechRecognizer = null;
        }

        listening = false;
    }
}
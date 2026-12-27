package com.doma_assist.voice;

import android.content.Context;
import android.media.AudioAttributes;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

/**
 * Gerencia o mecanismo de síntese de voz em português do Brasil e seu ciclo de
 * vida.
 */
public class SpeechHelper {

    private TextToSpeech textToSpeech;
    private boolean ready = false;

    /**
     * Inicializa de forma assíncrona a síntese de voz em português do Brasil.
     *
     * @param context Contexto utilizado para inicializar o mecanismo.
     */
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

    /**
     * Informa se a síntese de voz foi inicializada com um idioma compatível.
     *
     * @return true se o mecanismo estiver pronto.
     */
    public boolean isReady() {
        return ready;
    }

    /**
     * Solicita a leitura do texto, substituindo a fila de reprodução anterior.
     *
     * @param text Texto a ser sintetizado.
     * @return true se a solicitação de reprodução for aceita.
     */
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

    /**
     * Interrompe a reprodução em andamento.
     */
    public void stop() {

        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    /**
     * Interrompe a reprodução e libera os recursos do mecanismo de voz.
     */
    public void shutdown() {

        ready = false;

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }
}
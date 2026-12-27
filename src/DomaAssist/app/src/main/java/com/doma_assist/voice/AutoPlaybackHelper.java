package com.doma_assist.voice;

import android.os.Handler;
import android.os.Looper;

/**
 * Coordena a reprodução automática enquanto aguarda a inicialização do mecanismo de
 * síntese de voz.
 */
public class AutoPlaybackHelper {

    private static final int MAX_ATTEMPTS = 50;
    private static final long RETRY_INTERVAL = 100;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    /**
     * Aguarda a disponibilidade da síntese de voz antes de executar a ação de
     * reprodução. Após o limite de tentativas, a ação trata a indisponibilidade.
     *
     * @param speechHelper Mecanismo de síntese de voz consultado.
     * @param playbackAction Ação de reprodução e tratamento de falhas.
     */
    public void start(
            SpeechHelper speechHelper,
            Runnable playbackAction) {

        cancel();

        handler.post(new Runnable() {

            private int attempts = 0;

            @Override
            public void run() {

                if (speechHelper.isReady()) {

                    playbackAction.run();

                } else if (attempts < MAX_ATTEMPTS) {

                    attempts++;

                    handler.postDelayed(
                            this,
                            RETRY_INTERVAL
                    );

                } else {

                    playbackAction.run();
                }
            }
        });
    }

    /**
     * Remove as tentativas pendentes de reprodução automática.
     */
    public void cancel() {

        handler.removeCallbacksAndMessages(null);
    }
}
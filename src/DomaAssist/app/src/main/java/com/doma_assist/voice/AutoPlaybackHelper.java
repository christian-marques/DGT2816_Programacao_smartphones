package com.doma_assist.voice;

import android.os.Handler;
import android.os.Looper;

public class AutoPlaybackHelper {

    private static final int MAX_ATTEMPTS = 50;
    private static final long RETRY_INTERVAL = 100;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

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

    public void cancel() {

        handler.removeCallbacksAndMessages(null);
    }
}
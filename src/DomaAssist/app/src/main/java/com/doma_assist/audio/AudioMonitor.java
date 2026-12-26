package com.doma_assist.audio;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

public class AudioMonitor {

    private final AudioManager audioManager;
    private final Runnable onAudioChanged;
    private boolean monitoring = false;

    public AudioMonitor(Context context, Runnable onAudioChanged) {

        this.audioManager = (AudioManager)
                context.getSystemService(Context.AUDIO_SERVICE);

        this.onAudioChanged = onAudioChanged;
    }

    private final AudioDeviceCallback audioCallback =
            new AudioDeviceCallback() {

                @Override
                public void onAudioDevicesAdded(
                        AudioDeviceInfo[] addedDevices) {

                    super.onAudioDevicesAdded(addedDevices);
                    onAudioChanged.run();
                }

                @Override
                public void onAudioDevicesRemoved(
                        AudioDeviceInfo[] removedDevices) {

                    super.onAudioDevicesRemoved(removedDevices);
                    onAudioChanged.run();
                }
            };

    // Starts audio device monitoring
    public void startMonitoring() {

        if (audioManager != null && !monitoring) {

            audioManager.registerAudioDeviceCallback(
                    audioCallback,
                    new Handler(Looper.getMainLooper()));

            monitoring = true;
        }
    }

    // Stops audio device monitoring
    public void stopMonitoring() {

        if (audioManager != null && monitoring) {

            audioManager.unregisterAudioDeviceCallback(
                    audioCallback);

            monitoring = false;
        }
    }
}
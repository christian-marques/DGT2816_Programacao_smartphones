package com.doma_assist.audio;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

/**
 * Monitora alterações nos dispositivos de áudio e comunica a interface na thread
 * principal.
 */
public class AudioMonitor {

    private final AudioManager audioManager;
    private final Runnable onAudioChanged;
    private boolean monitoring = false;

    /**
     * Configura o monitor e a ação executada quando as saídas de áudio mudam.
     *
     * @param context Contexto utilizado para acessar o serviço de áudio.
     * @param onAudioChanged Ação de atualização executada na thread principal.
     */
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

    /**
     * Registra o monitoramento na thread principal, evitando registros duplicados.
     */
    public void startMonitoring() {

        if (audioManager != null && !monitoring) {

            audioManager.registerAudioDeviceCallback(
                    audioCallback,
                    new Handler(Looper.getMainLooper()));

            monitoring = true;
        }
    }

    /**
     * Remove o callback registrado para evitar atualizações fora do ciclo de vida
     * da tela.
     */
    public void stopMonitoring() {

        if (audioManager != null && monitoring) {

            audioManager.unregisterAudioDeviceCallback(
                    audioCallback);

            monitoring = false;
        }
    }
}
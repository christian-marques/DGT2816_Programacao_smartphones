package com.doma_assist.audio;

import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

/**
 * Consulta as saídas de áudio disponíveis no dispositivo, incluindo alto-falante
 * integrado e Bluetooth A2DP.
 */
public class AudioHelper {

    private final Context context;
    private final AudioManager audioManager;

    /**
     * Inicializa o acesso aos serviços de áudio do sistema.
     *
     * @param context Contexto utilizado para consultar os serviços do Android.
     */
    public AudioHelper(Context context) {
        this.context = context;
        this.audioManager = (AudioManager)
                context.getSystemService(Context.AUDIO_SERVICE);
    }

    /**
     * Verifica se existe uma saída de áudio do tipo solicitado.
     *
     * @param type Tipo de saída definido em AudioDeviceInfo.
     * @return true se uma saída desse tipo estiver disponível.
     */
    public boolean audioOutputAvailable(int type) {

        if (!context.getPackageManager().hasSystemFeature(
                PackageManager.FEATURE_AUDIO_OUTPUT)) {
            return false;
        }

        if (audioManager == null) {
            return false;
        }

        AudioDeviceInfo[] devices = audioManager.getDevices(
                AudioManager.GET_DEVICES_OUTPUTS);

        for (AudioDeviceInfo device : devices) {
            if (device.getType() == type) {
                return true;
            }
        }

        return false;
    }

    /**
     * Verifica a disponibilidade do alto-falante integrado.
     *
     * @return true se a saída integrada estiver disponível.
     */
    public boolean isSpeakerAvailable() {
        return audioOutputAvailable(
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);
    }

    /**
     * Verifica a presença de uma saída Bluetooth A2DP.
     *
     * @return true se uma saída A2DP estiver disponível.
     */
    public boolean isBluetoothHeadsetConnected() {
        return audioOutputAvailable(
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP);
    }
}
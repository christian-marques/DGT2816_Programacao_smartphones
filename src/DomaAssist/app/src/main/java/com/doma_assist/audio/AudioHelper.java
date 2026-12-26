package com.doma_assist.audio;

import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

public class AudioHelper {

    private final Context context;
    private final AudioManager audioManager;

    // Constructor
    public AudioHelper(Context context) {
        this.context = context;
        this.audioManager = (AudioManager)
                context.getSystemService(Context.AUDIO_SERVICE);
    }

    // Checks if an audio output is available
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

    // Checks the built-in speaker
    public boolean isSpeakerAvailable() {
        return audioOutputAvailable(
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);
    }

    // Checks the Bluetooth headset
    public boolean isBluetoothHeadsetConnected() {
        return audioOutputAvailable(
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP);
    }
}
package com.doma_assist.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Recebe o disparo do lembrete programado e solicita a publicação da notificação
 * local.
 */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(
            Context context,
            Intent intent) {

        NotificationHelper notificationHelper =
                new NotificationHelper(context);

        notificationHelper.sendNotification(
                NotificationHelper.TYPE_REMINDER
        );
    }
}
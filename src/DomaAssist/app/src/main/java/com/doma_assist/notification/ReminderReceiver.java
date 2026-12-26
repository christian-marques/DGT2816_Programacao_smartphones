package com.doma_assist.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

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
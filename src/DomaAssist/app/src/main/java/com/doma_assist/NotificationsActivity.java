package com.doma_assist;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.doma_assist.notification.NotificationHelper;
import com.doma_assist.notification.ReminderReceiver;

public class NotificationsActivity extends AppCompatActivity {

    private NotificationHelper notificationHelper;

    private int pendingType = 0;

    // Notification permission

    private final ActivityResultLauncher<String>
            notificationPermission = registerForActivityResult(

            new ActivityResultContracts.RequestPermission(),

            granted -> {

                int type = pendingType;
                pendingType = 0;

                if (granted && type != 0) {

                    executeAction(type);

                } else if (!granted) {

                    showMessage(
                            R.string.notification_permission_denied
                    );
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_notifications);

        notificationHelper =
                new NotificationHelper(this);

        if (savedInstanceState != null) {

            pendingType =
                    savedInstanceState.getInt("pendingType", 0);
        }

        // Message notification

        findViewById(R.id.buttonNotifyMessage)
                .setOnClickListener(v ->
                        requestNotification(
                                NotificationHelper.TYPE_MESSAGE
                        ));

        // Instruction notification

        findViewById(R.id.buttonNotifyInstruction)
                .setOnClickListener(v ->
                        requestNotification(
                                NotificationHelper.TYPE_INSTRUCTION
                        ));

        // Alert notification

        findViewById(R.id.buttonNotifyAlert)
                .setOnClickListener(v ->
                        requestNotification(
                                NotificationHelper.TYPE_ALERT
                        ));

        // Scheduled reminder

        findViewById(R.id.buttonReminder)
                .setOnClickListener(v ->
                        requestNotification(
                                NotificationHelper.TYPE_REMINDER
                        ));

        // Back navigation

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }

    // Request permission when necessary

    private void requestNotification(int type) {

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            pendingType = type;

            notificationPermission.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );

            return;
        }

        executeAction(type);
    }

    // Execute selected action

    private void executeAction(int type) {

        if (!notificationHelper.canNotify()) {

            showMessage(R.string.notification_error);
            return;
        }

        if (type == NotificationHelper.TYPE_REMINDER) {

            scheduleReminder();

        } else {

            boolean sent =
                    notificationHelper.sendNotification(type);

            showMessage(
                    sent
                            ? R.string.notification_sent
                            : R.string.notification_error
            );
        }
    }

    // Schedule a reminder

    private void scheduleReminder() {

        AlarmManager alarmManager =
                getSystemService(AlarmManager.class);

        if (alarmManager == null) {

            showMessage(R.string.reminder_error);
            return;
        }

        Intent intent = new Intent(
                this,
                ReminderReceiver.class
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        this,
                        104,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        long triggerTime =
                SystemClock.elapsedRealtime() + 10000;

        try {

            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerTime,
                    pendingIntent
            );

            showMessage(R.string.reminder_scheduled);

        } catch (RuntimeException e) {

            showMessage(R.string.reminder_error);
        }
    }

    private void showMessage(int resource) {

        Toast.makeText(
                this,
                resource,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("pendingType", pendingType);

        super.onSaveInstanceState(outState);
    }
}
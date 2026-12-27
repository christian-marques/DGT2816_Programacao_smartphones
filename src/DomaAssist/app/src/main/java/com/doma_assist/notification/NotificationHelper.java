package com.doma_assist.notification;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.doma_assist.AlertsActivity;
import com.doma_assist.InstructionsActivity;
import com.doma_assist.MainActivity;
import com.doma_assist.MessagesActivity;
import com.doma_assist.R;

/**
 * Configura canais e publica notificações locais com navegação para as telas
 * correspondentes.
 */
public class NotificationHelper {

    private static final String CHANNEL_GENERAL =
            "doma_general";

    private static final String CHANNEL_ALERTS =
            "doma_alerts";

    private static final String CHANNEL_REMINDERS =
            "doma_reminders";

    public static final int TYPE_MESSAGE = 101;
    public static final int TYPE_INSTRUCTION = 102;
    public static final int TYPE_ALERT = 103;
    public static final int TYPE_REMINDER = 104;
    public static final String EXTRA_TITLE =
            "com.doma_assist.NOTIFICATION_TITLE";
    public static final String EXTRA_CONTENT =
            "com.doma_assist.NOTIFICATION_CONTENT";

    private final Context context;

    /**
     * Inicializa o gerenciador e registra os canais de notificação.
     *
     * @param context Contexto utilizado para acessar os serviços do sistema.
     */
    public NotificationHelper(Context context) {

        this.context = context.getApplicationContext();

        createChannels();
    }


    private void createChannels() {

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        if (manager == null) {
            return;
        }

        NotificationChannel generalChannel =
                new NotificationChannel(
                        CHANNEL_GENERAL,
                        context.getString(
                                R.string.notification_channel_general
                        ),
                        NotificationManager.IMPORTANCE_DEFAULT
                );

        NotificationChannel alertChannel =
                new NotificationChannel(
                        CHANNEL_ALERTS,
                        context.getString(
                                R.string.notification_channel_alerts
                        ),
                        NotificationManager.IMPORTANCE_HIGH
                );

        NotificationChannel reminderChannel =
                new NotificationChannel(
                        CHANNEL_REMINDERS,
                        context.getString(
                                R.string.notification_channel_reminders
                        ),
                        NotificationManager.IMPORTANCE_DEFAULT
                );

        manager.createNotificationChannel(generalChannel);
        manager.createNotificationChannel(alertChannel);
        manager.createNotificationChannel(reminderChannel);
    }


    /**
     * Verifica a autorização de publicação e a habilitação global das notificações.
     *
     * @return true se a publicação estiver autorizada globalmente.
     */
    public boolean canNotify() {

        if (Build.VERSION.SDK_INT >= 33) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                return false;
            }
        }

        return NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled();
    }


    /**
     * Seleciona o conteúdo e a tela de destino conforme o tipo de notificação.
     *
     * @param type Identificador do tipo de notificação.
     * @return true se a solicitação de publicação for aceita.
     */
    public boolean sendNotification(int type) {

        switch (type) {

            case TYPE_MESSAGE:

                return showNotification(
                        TYPE_MESSAGE,
                        CHANNEL_GENERAL,
                        R.string.message_subtitle,
                        R.string.message_content,
                        MessagesActivity.class,
                        NotificationCompat.PRIORITY_DEFAULT
                );

            case TYPE_INSTRUCTION:

                return showNotification(
                        TYPE_INSTRUCTION,
                        CHANNEL_GENERAL,
                        R.string.instruction_subtitle,
                        R.string.instruction_content,
                        InstructionsActivity.class,
                        NotificationCompat.PRIORITY_DEFAULT
                );

            case TYPE_ALERT:

                return showNotification(
                        TYPE_ALERT,
                        CHANNEL_ALERTS,
                        R.string.alert_title,
                        R.string.alert_content,
                        AlertsActivity.class,
                        NotificationCompat.PRIORITY_HIGH
                );

            case TYPE_REMINDER:

                return showNotification(
                        TYPE_REMINDER,
                        CHANNEL_REMINDERS,
                        R.string.reminder_title,
                        R.string.reminder_content,
                        InstructionsActivity.class,
                        NotificationCompat.PRIORITY_DEFAULT
                );

            default:
                return false;
        }
    }


    // Vincula a notificação à tela de destino e solicita leitura ao abrir.
    @SuppressLint("MissingPermission")
    private boolean showNotification(
            int notificationId,
            String channel,
            int titleResource,
            int contentResource,
            Class<?> targetActivity,
            int priority) {

        if (!canNotify()) {
            return false;
        }

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        if (manager == null) {
            return false;
        }

        NotificationChannel notificationChannel =
                manager.getNotificationChannel(channel);

        if (notificationChannel == null
                || notificationChannel.getImportance()
                == NotificationManager.IMPORTANCE_NONE) {

            return false;
        }

        Intent intent = new Intent(
                context,
                targetActivity
        );

        intent.putExtra(
                MainActivity.EXTRA_AUTO_PLAY,
                true
        );

        intent.putExtra(
                EXTRA_TITLE,
                context.getString(titleResource)
        );

        intent.putExtra(
                EXTRA_CONTENT,
                context.getString(contentResource)
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        notificationId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        String title =
                context.getString(titleResource);

        String content =
                context.getString(contentResource);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        channel
                )
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(content)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(content)
                        )
                        .setPriority(priority)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        try {

            NotificationManagerCompat
                    .from(context)
                    .notify(notificationId, builder.build());

            return true;

        } catch (SecurityException e) {

            return false;
        }
    }
}
/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : NotificationHelper.java
 * Description : API Android Notifications : canal de notification et envoi d'une
 *               notification quand une intervention change de statut. Un clic sur la
 *               notification ouvre le détail du signalement (PendingIntent).
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus;

import android.Manifest;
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

public final class NotificationHelper {

    private static final String CANAL_ID = "suivi_interventions";

    private NotificationHelper() { }

    /** Crée le canal de notification (obligatoire depuis Android 8). */
    public static void creerCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(CANAL_ID,
                    context.getString(R.string.canal_nom), NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription(context.getString(R.string.canal_description));
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(canal);
        }
    }

    /** Depuis Android 13, l'utilisateur doit autoriser les notifications. */
    public static boolean estAutorise(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Notifie l'avancement d'une intervention liée à un signalement. */
    public static void notifierIntervention(Context context, long signalementId,
                                            String titreSignalement, String statut) {
        if (!estAutorise(context)) return;
        creerCanal(context);

        // Clic sur la notification -> détail du signalement
        Intent intent = new Intent(context, DetailSignalementActivity.class);
        intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, signalementId);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, (int) signalementId,
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.drawable.ic_leaf)
                .setContentTitle(context.getString(R.string.notif_titre, statut))
                .setContentText(titreSignalement)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context).notify((int) signalementId, builder.build());
        } catch (SecurityException e) {
            // Permission retirée entre-temps : on ignore
        }
    }
}

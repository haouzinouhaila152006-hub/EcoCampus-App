/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : ConnectiviteReceiver.java
 * Description : BroadcastReceiver qui détecte les changements de connexion réseau.
 *               Enregistré dynamiquement par EcoInfoActivity : quand Internet revient,
 *               les indicateurs environnementaux sont rechargés automatiquement.
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

public class ConnectiviteReceiver extends BroadcastReceiver {

    /** Action à exécuter quand l'état de la connexion change. */
    public interface Ecouteur {
        void onConnexionChangee(boolean connecte);
    }

    private final Ecouteur ecouteur;

    public ConnectiviteReceiver(Ecouteur ecouteur) {
        this.ecouteur = ecouteur;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
            ecouteur.onConnexionChangee(estConnecte(context));
        }
    }

    public static boolean estConnecte(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}

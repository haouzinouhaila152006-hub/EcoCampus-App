/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : Session.java
 * Description : Informations de l'utilisateur connecté (nom, profil) et clés des extras d'Intent
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.content.Context;
import android.content.SharedPreferences;

public final class Session {

    // Clés utilisées avec putExtra() / getXxxExtra()
    public static final String EXTRA_NOM = "extra_nom";
    public static final String EXTRA_PROFIL = "extra_profil";
    public static final String EXTRA_SIGNALEMENT_ID = "extra_signalement_id";
    public static final String EXTRA_INTERVENTION_ID = "extra_intervention_id";
    public static final String EXTRA_FILTRE_STATUT = "extra_filtre_statut";

    public static final String PROFIL_ETUDIANT = "Étudiant / Personnel";
    public static final String PROFIL_AGENT = "Agent technique";

    public static String nom = "Invité";
    public static String profil = PROFIL_ETUDIANT;

    private Session() { }

    private static final String PREFS = "ecocampus_session";

    public static boolean estAgent() {
        return PROFIL_AGENT.equals(profil);
    }

    /** Mémorise l'utilisateur connecté (SharedPreferences). */
    public static void enregistrer(Context context, String nomUtilisateur, String profilUtilisateur) {
        nom = nomUtilisateur;
        profil = profilUtilisateur;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("nom", nom).putString("profil", profil).apply();
    }

    /** Restaure la session si Android a recréé l'application. */
    public static void restaurer(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        nom = prefs.getString("nom", nom);
        profil = prefs.getString("profil", profil);
    }

    public static void deconnecter(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
        nom = "Invité";
        profil = PROFIL_ETUDIANT;
    }

    /** Initiale affichée dans l'avatar de l'accueil. */
    public static String initiale() {
        return (nom == null || nom.isEmpty()) ? "?" : nom.substring(0, 1).toUpperCase();
    }
}

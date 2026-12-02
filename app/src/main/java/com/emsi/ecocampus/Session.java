/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : Session.java
 * Description : Informations de l'utilisateur connecté (nom, profil) et clés des extras d'Intent
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

public final class Session {

    // Clés utilisées avec putExtra() / getXxxExtra()
    public static final String EXTRA_NOM = "extra_nom";
    public static final String EXTRA_PROFIL = "extra_profil";
    public static final String EXTRA_SIGNALEMENT_ID = "extra_signalement_id";
    public static final String EXTRA_INTERVENTION_ID = "extra_intervention_id";

    public static final String PROFIL_ETUDIANT = "Étudiant / Personnel";
    public static final String PROFIL_AGENT = "Agent technique";

    public static String nom = "Invité";
    public static String profil = PROFIL_ETUDIANT;

    private Session() { }

    public static boolean estAgent() {
        return PROFIL_AGENT.equals(profil);
    }
}

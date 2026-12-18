/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : DataRepository.java
 * Description : Point d'accès unique aux données pour les activités.
 *               Les données sont stockées dans SQLite via DatabaseHelper :
 *               elles sont conservées après la fermeture de l'application.
 *               Contient aussi la règle métier : le statut d'un signalement
 *               suit l'avancement de son intervention.
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus.data;

import android.content.Context;
import android.database.Cursor;

import com.emsi.ecocampus.Session;
import com.emsi.ecocampus.model.Intervention;
import com.emsi.ecocampus.model.Signalement;

import java.util.List;

public class DataRepository {

    private static DataRepository instance;
    private final DatabaseHelper databaseHelper;

    /** Bâtiments du campus et coordonnées GPS approximatives (à adapter à votre campus). */
    public static final String[] BATIMENTS = {
            "Bâtiment A - Amphis", "Bâtiment B - Salles TD", "Bâtiment C - Laboratoires",
            "Bibliothèque", "Cafétéria", "Parking", "Espaces verts"
    };
    private static final double[][] COORDONNEES = {
            {33.5899, -7.6039}, {33.5902, -7.6034}, {33.5896, -7.6030},
            {33.5905, -7.6042}, {33.5893, -7.6045}, {33.5888, -7.6036}, {33.5908, -7.6028}
    };

    public static synchronized DataRepository getInstance(Context context) {
        if (instance == null) {
            instance = new DataRepository(context.getApplicationContext());
        }
        return instance;
    }

    private DataRepository(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // ------------------------------------------------------------ Bâtiments
    public static double[] getCoordonnees(String batiment) {
        for (int i = 0; i < BATIMENTS.length; i++) {
            if (BATIMENTS[i].equals(batiment)) return COORDONNEES[i];
        }
        return COORDONNEES[0];
    }

    // ------------------------------------------------------------ Signalements (CRUD)
    /** null pour l'agent (tout voir), le nom de l'utilisateur pour un étudiant / personnel. */
    private static String auteurFiltre() {
        return Session.estAgent() ? null : Session.nom;
    }

    /** Signalements visibles par l'utilisateur connecté. */
    public List<Signalement> getSignalementsParStatut(String statut) {
        return databaseHelper.getSignalementsParStatut(statut, auteurFiltre());
    }

    /** Tous les signalements (agent : choix d'un signalement à traiter). */
    public List<Signalement> getTousLesSignalements(String statut) {
        return databaseHelper.getSignalementsParStatut(statut, null);
    }

    public Signalement getSignalement(long id) {
        return databaseHelper.getSignalement(id);
    }

    public long ajouterSignalement(Signalement s) {
        long id = databaseHelper.ajouterSignalement(s);
        s.setId(id);
        return id;
    }

    public void modifierSignalement(Signalement s) {
        databaseHelper.modifierSignalement(s);
    }

    public void supprimerSignalement(long id) {
        databaseHelper.supprimerSignalement(id);
    }

    public int compterParStatut(String statut) {
        return databaseHelper.compterParStatut(statut, auteurFiltre());
    }

    // ------------------------------------------------------------ Interventions (CRUD)
    /** Cursor destiné au SimpleCursorAdapter de ListeInterventionsActivity. */
    public Cursor afficherInterventions() {
        return databaseHelper.afficherInterventions(auteurFiltre());
    }

    public List<Intervention> getInterventionsDuSignalement(long signalementId) {
        return databaseHelper.getInterventionsDuSignalement(signalementId);
    }

    public Intervention getIntervention(long id) {
        return databaseHelper.getIntervention(id);
    }

    public long ajouterIntervention(Intervention i) {
        long id = databaseHelper.ajouterIntervention(i);
        i.setId(id);
        synchroniserStatut(i);
        return id;
    }

    public void modifierIntervention(Intervention i) {
        databaseHelper.modifierIntervention(i);
        synchroniserStatut(i);
    }

    public void supprimerIntervention(long id) {
        databaseHelper.supprimerIntervention(id);
    }

    /** Le statut du signalement suit l'avancement de son intervention. */
    private void synchroniserStatut(Intervention i) {
        String statut = Intervention.STATUT_TERMINEE.equals(i.getStatut())
                ? Signalement.STATUT_RESOLU : Signalement.STATUT_EN_COURS;
        databaseHelper.modifierStatutSignalement(i.getSignalementId(), statut);
    }
}

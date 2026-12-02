/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : DataRepository.java
 * Description : Source de données unique de l'application.
 *               Étape TP1 : données fictives en mémoire (ArrayList).
 *               Étape suivante : remplacer le contenu des méthodes par des appels SQLite,
 *               sans modifier les activités.
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus.data;

import com.emsi.ecocampus.model.Intervention;
import com.emsi.ecocampus.model.Signalement;

import java.util.ArrayList;
import java.util.List;

public class DataRepository {

    private static DataRepository instance;

    private final ArrayList<Signalement> signalements = new ArrayList<>();
    private final ArrayList<Intervention> interventions = new ArrayList<>();
    private long nextSignalementId = 1;
    private long nextInterventionId = 1;

    /** Bâtiments du campus et coordonnées GPS approximatives (à adapter à votre campus). */
    public static final String[] BATIMENTS = {
            "Bâtiment A - Amphis", "Bâtiment B - Salles TD", "Bâtiment C - Laboratoires",
            "Bibliothèque", "Cafétéria", "Parking", "Espaces verts"
    };
    private static final double[][] COORDONNEES = {
            {33.5899, -7.6039}, {33.5902, -7.6034}, {33.5896, -7.6030},
            {33.5905, -7.6042}, {33.5893, -7.6045}, {33.5888, -7.6036}, {33.5908, -7.6028}
    };

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    private DataRepository() {
        chargerDonneesFictives();
    }

    private void chargerDonneesFictives() {
        ajouterSignalement(new Signalement(0, "Poubelle de tri débordante", "Déchets / tri sélectif",
                BATIMENTS[4], "Moyenne", "Le conteneur à plastique déborde depuis deux jours.",
                "24/11/2026", Signalement.STATUT_OUVERT, "Sara", COORDONNEES[4][0], COORDONNEES[4][1]));
        ajouterSignalement(new Signalement(0, "Fuite d'eau aux sanitaires", "Fuite d'eau",
                BATIMENTS[1], "Haute", "Robinet qui coule en continu au 1er étage.",
                "25/11/2026", Signalement.STATUT_EN_COURS, "Youssef", COORDONNEES[1][0], COORDONNEES[1][1]));
        ajouterSignalement(new Signalement(0, "Lumières allumées la nuit", "Éclairage / énergie",
                BATIMENTS[0], "Moyenne", "L'amphi 2 reste éclairé toute la nuit.",
                "26/11/2026", Signalement.STATUT_OUVERT, "Imane", COORDONNEES[0][0], COORDONNEES[0][1]));
        ajouterSignalement(new Signalement(0, "Arrosage défectueux", "Espaces verts",
                BATIMENTS[6], "Basse", "Un arroseur automatique est cassé près de l'entrée.",
                "20/11/2026", Signalement.STATUT_RESOLU, "Omar", COORDONNEES[6][0], COORDONNEES[6][1]));
        ajouterSignalement(new Signalement(0, "Climatisation fenêtres ouvertes", "Éclairage / énergie",
                BATIMENTS[2], "Basse", "Clim en marche avec les fenêtres ouvertes au labo C3.",
                "27/11/2026", Signalement.STATUT_OUVERT, "Sara", COORDONNEES[2][0], COORDONNEES[2][1]));

        ajouterIntervention(new Intervention(0, 2, "Fuite d'eau aux sanitaires", "Karim (plomberie)",
                "28/11/2026", "09:30", Intervention.STATUT_EN_COURS, "Joint à remplacer."));
        ajouterIntervention(new Intervention(0, 4, "Arrosage défectueux", "Hassan (espaces verts)",
                "21/11/2026", "14:00", Intervention.STATUT_TERMINEE, "Arroseur remplacé."));
    }

    // ------------------------------------------------------------ Bâtiments
    public static double[] getCoordonnees(String batiment) {
        for (int i = 0; i < BATIMENTS.length; i++) {
            if (BATIMENTS[i].equals(batiment)) return COORDONNEES[i];
        }
        return COORDONNEES[0];
    }

    // ------------------------------------------------------------ Signalements (CRUD)
    public List<Signalement> getSignalements() {
        return new ArrayList<>(signalements);
    }

    /** Filtre par statut ; "Tous" ou null retourne tout. */
    public List<Signalement> getSignalementsParStatut(String statut) {
        if (statut == null || statut.equals("Tous")) return getSignalements();
        ArrayList<Signalement> resultat = new ArrayList<>();
        for (Signalement s : signalements) {
            if (s.getStatut().equals(statut)) resultat.add(s);
        }
        return resultat;
    }

    public Signalement getSignalement(long id) {
        for (Signalement s : signalements) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    public long ajouterSignalement(Signalement s) {
        s.setId(nextSignalementId++);
        signalements.add(0, s); // le plus récent en premier
        return s.getId();
    }

    public void modifierSignalement(Signalement modifie) {
        for (int i = 0; i < signalements.size(); i++) {
            if (signalements.get(i).getId() == modifie.getId()) {
                signalements.set(i, modifie);
                // garder le titre à jour dans les interventions liées
                for (Intervention it : interventions) {
                    if (it.getSignalementId() == modifie.getId()) it.setTitreSignalement(modifie.getTitre());
                }
                return;
            }
        }
    }

    public void supprimerSignalement(long id) {
        signalements.removeIf(s -> s.getId() == id);
        interventions.removeIf(i -> i.getSignalementId() == id);
    }

    public int compterParStatut(String statut) {
        return getSignalementsParStatut(statut).size();
    }

    // ------------------------------------------------------------ Interventions (CRUD)
    public List<Intervention> getInterventions() {
        return new ArrayList<>(interventions);
    }

    public List<Intervention> getInterventionsDuSignalement(long signalementId) {
        ArrayList<Intervention> resultat = new ArrayList<>();
        for (Intervention i : interventions) {
            if (i.getSignalementId() == signalementId) resultat.add(i);
        }
        return resultat;
    }

    public Intervention getIntervention(long id) {
        for (Intervention i : interventions) {
            if (i.getId() == id) return i;
        }
        return null;
    }

    public long ajouterIntervention(Intervention i) {
        i.setId(nextInterventionId++);
        interventions.add(0, i);
        synchroniserStatut(i);
        return i.getId();
    }

    public void modifierIntervention(Intervention modifiee) {
        for (int k = 0; k < interventions.size(); k++) {
            if (interventions.get(k).getId() == modifiee.getId()) {
                interventions.set(k, modifiee);
                synchroniserStatut(modifiee);
                return;
            }
        }
    }

    public void supprimerIntervention(long id) {
        interventions.removeIf(i -> i.getId() == id);
    }

    /** Le statut du signalement suit l'avancement de son intervention. */
    private void synchroniserStatut(Intervention i) {
        Signalement s = getSignalement(i.getSignalementId());
        if (s == null) return;
        switch (i.getStatut()) {
            case Intervention.STATUT_TERMINEE:
                s.setStatut(Signalement.STATUT_RESOLU);
                break;
            case Intervention.STATUT_EN_COURS:
            case Intervention.STATUT_PLANIFIEE:
                s.setStatut(Signalement.STATUT_EN_COURS);
                break;
        }
    }
}

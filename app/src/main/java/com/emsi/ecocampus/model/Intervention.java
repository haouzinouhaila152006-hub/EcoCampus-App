/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : Intervention.java
 * Description : Modèle d'une intervention planifiée pour traiter un signalement
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus.model;

public class Intervention {

    public static final String STATUT_PLANIFIEE = "Planifiée";
    public static final String STATUT_EN_COURS = "En cours";
    public static final String STATUT_TERMINEE = "Terminée";

    private long id;
    private long signalementId;
    private String titreSignalement;
    private String agent;
    private String date;
    private String heure;
    private String statut;
    private String commentaire;

    public Intervention() {
        this.statut = STATUT_PLANIFIEE;
    }

    public Intervention(long id, long signalementId, String titreSignalement, String agent,
                        String date, String heure, String statut, String commentaire) {
        this.id = id;
        this.signalementId = signalementId;
        this.titreSignalement = titreSignalement;
        this.agent = agent;
        this.date = date;
        this.heure = heure;
        this.statut = statut;
        this.commentaire = commentaire;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSignalementId() { return signalementId; }
    public void setSignalementId(long signalementId) { this.signalementId = signalementId; }
    public String getTitreSignalement() { return titreSignalement; }
    public void setTitreSignalement(String titreSignalement) { this.titreSignalement = titreSignalement; }
    public String getAgent() { return agent; }
    public void setAgent(String agent) { this.agent = agent; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    @Override
    public String toString() {
        return titreSignalement;
    }
}

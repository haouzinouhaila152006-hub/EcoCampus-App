/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : Signalement.java
 * Description : Modèle d'un signalement écologique (problème constaté sur le campus)
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus.model;

public class Signalement {

    public static final String STATUT_OUVERT = "Ouvert";
    public static final String STATUT_EN_COURS = "En cours";
    public static final String STATUT_RESOLU = "Résolu";

    private long id;
    private String titre;
    private String categorie;
    private String batiment;
    private String priorite;
    private String description;
    private String date;
    private String statut;
    private String auteur;
    private double latitude;
    private double longitude;
    private String photoPath;      // chemin de la photo (peut être null)
    private boolean suiviNotifie;  // l'auteur souhaite être notifié

    public Signalement() {
        this.statut = STATUT_OUVERT;
    }

    public Signalement(long id, String titre, String categorie, String batiment, String priorite,
                       String description, String date, String statut, String auteur,
                       double latitude, double longitude) {
        this.id = id;
        this.titre = titre;
        this.categorie = categorie;
        this.batiment = batiment;
        this.priorite = priorite;
        this.description = description;
        this.date = date;
        this.statut = statut;
        this.auteur = auteur;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getBatiment() { return batiment; }
    public void setBatiment(String batiment) { this.batiment = batiment; }
    public String getPriorite() { return priorite; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public boolean isSuiviNotifie() { return suiviNotifie; }
    public void setSuiviNotifie(boolean suiviNotifie) { this.suiviNotifie = suiviNotifie; }

    @Override
    public String toString() {
        return titre;
    }
}

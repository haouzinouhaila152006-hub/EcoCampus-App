/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : DatabaseHelper.java
 * Description : Base de données SQLite (SQLiteOpenHelper) : création des tables
 *               signalement et intervention, données initiales et opérations CRUD
 *               (ContentValues, insert, update, delete, rawQuery, Cursor).
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.emsi.ecocampus.model.Intervention;
import com.emsi.ecocampus.model.Signalement;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ecocampus.db";
    private static final int DB_VERSION = 1;

    // ---------------------------------------------------------- Table signalement
    public static final String TABLE_SIGNALEMENT = "signalement";
    public static final String COL_ID = "id";
    public static final String COL_TITRE = "titre";
    public static final String COL_CATEGORIE = "categorie";
    public static final String COL_BATIMENT = "batiment";
    public static final String COL_PRIORITE = "priorite";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATE = "date";
    public static final String COL_STATUT = "statut";
    public static final String COL_AUTEUR = "auteur";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_PHOTO = "photo_path";
    public static final String COL_SUIVI = "suivi_notifie";

    // ---------------------------------------------------------- Table intervention
    public static final String TABLE_INTERVENTION = "intervention";
    public static final String COL_SIGNALEMENT_ID = "signalement_id";
    public static final String COL_AGENT = "agent";
    public static final String COL_HEURE = "heure";
    public static final String COL_COMMENTAIRE = "commentaire";

    // Colonnes calculées pour l'affichage avec SimpleCursorAdapter
    public static final String COL_TITRE_SIGNALEMENT = "titre_signalement";
    public static final String COL_DETAILS = "details";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /** Active les clés étrangères (ON DELETE CASCADE). */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /** Appelée une seule fois, à la première ouverture de la base. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlSignalement = "CREATE TABLE " + TABLE_SIGNALEMENT + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITRE + " TEXT NOT NULL, " +
                COL_CATEGORIE + " TEXT NOT NULL, " +
                COL_BATIMENT + " TEXT NOT NULL, " +
                COL_PRIORITE + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_STATUT + " TEXT NOT NULL, " +
                COL_AUTEUR + " TEXT, " +
                COL_LATITUDE + " REAL, " +
                COL_LONGITUDE + " REAL, " +
                COL_PHOTO + " TEXT, " +
                COL_SUIVI + " INTEGER DEFAULT 0)";

        String sqlIntervention = "CREATE TABLE " + TABLE_INTERVENTION + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SIGNALEMENT_ID + " INTEGER NOT NULL, " +
                COL_AGENT + " TEXT NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_HEURE + " TEXT NOT NULL, " +
                COL_STATUT + " TEXT NOT NULL, " +
                COL_COMMENTAIRE + " TEXT, " +
                "FOREIGN KEY (" + COL_SIGNALEMENT_ID + ") REFERENCES " +
                TABLE_SIGNALEMENT + "(" + COL_ID + ") ON DELETE CASCADE)";

        db.execSQL(sqlSignalement);
        db.execSQL(sqlIntervention);
        insererDonneesInitiales(db);
    }

    /** Mise à jour du schéma : à compléter quand DB_VERSION passera à 2. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Exemple de migration future :
        // if (oldVersion < 2) {
        //     db.execSQL("ALTER TABLE signalement ADD COLUMN email TEXT");
        // }
    }

    /** Quelques enregistrements pour que l'application ne soit pas vide au premier lancement. */
    private void insererDonneesInitiales(SQLiteDatabase db) {
        long s1 = db.insert(TABLE_SIGNALEMENT, null, valeurs(new Signalement(0,
                "Poubelle de tri débordante", "Déchets / tri sélectif", "Cafétéria", "Moyenne",
                "Le conteneur à plastique déborde depuis deux jours.", "24/11/2026",
                Signalement.STATUT_OUVERT, "Sara", 33.5893, -7.6045)));
        long s2 = db.insert(TABLE_SIGNALEMENT, null, valeurs(new Signalement(0,
                "Fuite d'eau aux sanitaires", "Fuite d'eau", "Bâtiment B - Salles TD", "Haute",
                "Robinet qui coule en continu au 1er étage.", "25/11/2026",
                Signalement.STATUT_EN_COURS, "Youssef", 33.5902, -7.6034)));
        db.insert(TABLE_SIGNALEMENT, null, valeurs(new Signalement(0,
                "Lumières allumées la nuit", "Éclairage / énergie", "Bâtiment A - Amphis", "Moyenne",
                "L'amphi 2 reste éclairé toute la nuit.", "26/11/2026",
                Signalement.STATUT_OUVERT, "Imane", 33.5899, -7.6039)));
        long s4 = db.insert(TABLE_SIGNALEMENT, null, valeurs(new Signalement(0,
                "Arrosage défectueux", "Espaces verts", "Espaces verts", "Basse",
                "Un arroseur automatique est cassé près de l'entrée.", "20/11/2026",
                Signalement.STATUT_RESOLU, "Omar", 33.5908, -7.6028)));

        db.insert(TABLE_INTERVENTION, null, valeurs(new Intervention(0, s2, null,
                "Karim (plomberie)", "28/11/2026", "09:30", Intervention.STATUT_EN_COURS,
                "Joint à remplacer.")));
        db.insert(TABLE_INTERVENTION, null, valeurs(new Intervention(0, s4, null,
                "Hassan (espaces verts)", "21/11/2026", "14:00", Intervention.STATUT_TERMINEE,
                "Arroseur remplacé.")));
    }

    // ===================================================================== SIGNALEMENTS

    /** ContentValues d'un signalement (sans l'id, généré par SQLite). */
    private ContentValues valeurs(Signalement s) {
        ContentValues values = new ContentValues();
        values.put(COL_TITRE, s.getTitre());
        values.put(COL_CATEGORIE, s.getCategorie());
        values.put(COL_BATIMENT, s.getBatiment());
        values.put(COL_PRIORITE, s.getPriorite());
        values.put(COL_DESCRIPTION, s.getDescription());
        values.put(COL_DATE, s.getDate());
        values.put(COL_STATUT, s.getStatut());
        values.put(COL_AUTEUR, s.getAuteur());
        values.put(COL_LATITUDE, s.getLatitude());
        values.put(COL_LONGITUDE, s.getLongitude());
        values.put(COL_PHOTO, s.getPhotoPath());
        values.put(COL_SUIVI, s.isSuiviNotifie() ? 1 : 0);
        return values;
    }

    /** INSERT : retourne l'id du nouveau signalement, ou -1 en cas d'échec. */
    public long ajouterSignalement(Signalement s) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_SIGNALEMENT, null, valeurs(s));
    }

    /** UPDATE : retourne le nombre de lignes modifiées. */
    public int modifierSignalement(Signalement s) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_SIGNALEMENT, valeurs(s), COL_ID + " = ?",
                new String[]{String.valueOf(s.getId())});
    }

    /** UPDATE du statut seul (utilisé quand une intervention avance). */
    public int modifierStatutSignalement(long id, String statut) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUT, statut);
        return db.update(TABLE_SIGNALEMENT, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** DELETE : les interventions liées sont supprimées par ON DELETE CASCADE. */
    public int supprimerSignalement(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_SIGNALEMENT, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /**
     * SELECT : signalements filtrés par statut ("Tous" = pas de filtre), du plus récent au plus ancien.
     * La colonne id est renommée _id (obligatoire pour les CursorAdapter).
     */
    public Cursor afficherSignalements(String statut, String auteur) {
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT " + COL_ID + " AS _id, * FROM " + TABLE_SIGNALEMENT + " WHERE 1 = 1");
        ArrayList<String> args = new ArrayList<>();
        if (statut != null && !statut.equals("Tous")) {
            sql.append(" AND ").append(COL_STATUT).append(" = ?");
            args.add(statut);
        }
        if (auteur != null) { // étudiant : uniquement ses propres signalements
            sql.append(" AND ").append(COL_AUTEUR).append(" = ?");
            args.add(auteur);
        }
        sql.append(" ORDER BY ").append(COL_ID).append(" DESC");
        return db.rawQuery(sql.toString(), args.toArray(new String[0]));
    }

    /** Parcourt le Cursor et construit la liste d'objets (pour l'adaptateur personnalisé). */
    public List<Signalement> getSignalementsParStatut(String statut, String auteur) {
        ArrayList<Signalement> liste = new ArrayList<>();
        Cursor c = afficherSignalements(statut, auteur);
        while (c.moveToNext()) {
            liste.add(lireSignalement(c));
        }
        c.close();
        return liste;
    }

    public Signalement getSignalement(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_SIGNALEMENT + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        Signalement s = null;
        if (c.moveToFirst()) {
            s = lireSignalement(c);
        }
        c.close();
        return s;
    }

    public int compterParStatut(String statut, String auteur) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = (auteur == null)
                ? db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SIGNALEMENT + " WHERE " + COL_STATUT + " = ?",
                        new String[]{statut})
                : db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SIGNALEMENT + " WHERE " + COL_STATUT + " = ? AND "
                        + COL_AUTEUR + " = ?", new String[]{statut, auteur});
        int total = 0;
        if (c.moveToFirst()) {
            total = c.getInt(0);
        }
        c.close();
        return total;
    }

    private Signalement lireSignalement(Cursor c) {
        Signalement s = new Signalement(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITRE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORIE)),
                c.getString(c.getColumnIndexOrThrow(COL_BATIMENT)),
                c.getString(c.getColumnIndexOrThrow(COL_PRIORITE)),
                c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_STATUT)),
                c.getString(c.getColumnIndexOrThrow(COL_AUTEUR)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LATITUDE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_LONGITUDE)));
        s.setPhotoPath(c.getString(c.getColumnIndexOrThrow(COL_PHOTO)));
        s.setSuiviNotifie(c.getInt(c.getColumnIndexOrThrow(COL_SUIVI)) == 1);
        return s;
    }

    // ===================================================================== INTERVENTIONS

    private ContentValues valeurs(Intervention i) {
        ContentValues values = new ContentValues();
        values.put(COL_SIGNALEMENT_ID, i.getSignalementId());
        values.put(COL_AGENT, i.getAgent());
        values.put(COL_DATE, i.getDate());
        values.put(COL_HEURE, i.getHeure());
        values.put(COL_STATUT, i.getStatut());
        values.put(COL_COMMENTAIRE, i.getCommentaire());
        return values;
    }

    public long ajouterIntervention(Intervention i) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_INTERVENTION, null, valeurs(i));
    }

    public int modifierIntervention(Intervention i) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_INTERVENTION, valeurs(i), COL_ID + " = ?",
                new String[]{String.valueOf(i.getId())});
    }

    public int supprimerIntervention(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_INTERVENTION, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** Requête commune : intervention + titre du signalement (jointure). */
    private static final String SELECT_INTERVENTIONS =
            "SELECT i." + COL_ID + " AS _id, i.*, s." + COL_TITRE + " AS " + COL_TITRE_SIGNALEMENT + ", " +
            "(i." + COL_DATE + " || ' à ' || i." + COL_HEURE + " || ' • ' || i." + COL_AGENT +
            " || ' • ' || i." + COL_STATUT + ") AS " + COL_DETAILS +
            " FROM " + TABLE_INTERVENTION + " i JOIN " + TABLE_SIGNALEMENT + " s" +
            " ON s." + COL_ID + " = i." + COL_SIGNALEMENT_ID;

    /** SELECT pour la ListView des interventions (SimpleCursorAdapter : colonnes titre_signalement et details). */
    public Cursor afficherInterventions(String auteur) {
        SQLiteDatabase db = getReadableDatabase();
        if (auteur == null) {
            return db.rawQuery(SELECT_INTERVENTIONS + " ORDER BY i." + COL_ID + " DESC", null);
        }
        // étudiant : interventions liées à ses signalements
        return db.rawQuery(SELECT_INTERVENTIONS + " WHERE s." + COL_AUTEUR + " = ? ORDER BY i." + COL_ID + " DESC",
                new String[]{auteur});
    }

    public List<Intervention> getInterventionsDuSignalement(long signalementId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(SELECT_INTERVENTIONS + " WHERE i." + COL_SIGNALEMENT_ID + " = ?" +
                " ORDER BY i." + COL_ID + " DESC", new String[]{String.valueOf(signalementId)});
        ArrayList<Intervention> liste = new ArrayList<>();
        while (c.moveToNext()) {
            liste.add(lireIntervention(c));
        }
        c.close();
        return liste;
    }

    public Intervention getIntervention(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(SELECT_INTERVENTIONS + " WHERE i." + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        Intervention i = null;
        if (c.moveToFirst()) {
            i = lireIntervention(c);
        }
        c.close();
        return i;
    }

    private Intervention lireIntervention(Cursor c) {
        return new Intervention(
                c.getLong(c.getColumnIndexOrThrow("_id")),
                c.getLong(c.getColumnIndexOrThrow(COL_SIGNALEMENT_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITRE_SIGNALEMENT)),
                c.getString(c.getColumnIndexOrThrow(COL_AGENT)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_HEURE)),
                c.getString(c.getColumnIndexOrThrow(COL_STATUT)),
                c.getString(c.getColumnIndexOrThrow(COL_COMMENTAIRE)));
    }
}

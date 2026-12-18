/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : ListeInterventionsActivity.java
 * Description : Suivi des interventions lues dans SQLite et affichées dans une ListView
 *               avec un SimpleCursorAdapter (layout de ligne personnalisé item_intervention).
 *               Agent technique : met à jour une intervention ou en planifie une nouvelle (+).
 *               Étudiant / Personnel : consultation seule (ouvre le signalement concerné).
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.SimpleCursorAdapter;

import androidx.appcompat.app.AlertDialog;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.data.DatabaseHelper;
import com.emsi.ecocampus.model.Signalement;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ListeInterventionsActivity extends BaseActivity {

    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_interventions);
        configurerToolbar(getString(Session.estAgent() ? R.string.titre_interventions : R.string.suivi_demandes), true);

        ListView lv = findViewById(R.id.lvInterventions);
        TextView tvVide = findViewById(R.id.tvVide);
        if (!Session.estAgent()) tvVide.setText(R.string.suivi_vide_etudiant);
        lv.setEmptyView(tvVide);

        // Colonnes du Cursor (from) -> TextView de la ligne (to)
        String[] from = {DatabaseHelper.COL_TITRE_SIGNALEMENT, DatabaseHelper.COL_DETAILS};
        int[] to = {R.id.tvInterTitre, R.id.tvInterDetails};

        Cursor cursor = DataRepository.getInstance(this).afficherInterventions();
        adapter = new SimpleCursorAdapter(this, R.layout.item_intervention,
                cursor, from, to, 0);
        lv.setAdapter(adapter);

        // Avec un CursorAdapter, le paramètre id correspond à la colonne _id
        lv.setOnItemClickListener((parent, view, position, id) -> {
            if (Session.estAgent()) {
                // Agent : mise à jour de l'intervention
                Intent intent = new Intent(this, InterventionFormActivity.class);
                intent.putExtra(Session.EXTRA_INTERVENTION_ID, id);
                startActivity(intent);
            } else {
                // Étudiant / Personnel : consultation du signalement concerné
                Cursor c = (Cursor) parent.getItemAtPosition(position);
                long signalementId = c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COL_SIGNALEMENT_ID));
                Intent intent = new Intent(this, DetailSignalementActivity.class);
                intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, signalementId);
                startActivity(intent);
            }
        });

        // Bouton + réservé à l'agent technique
        FloatingActionButton fab = findViewById(R.id.fabNouvelleIntervention);
        fab.setVisibility(Session.estAgent() ? View.VISIBLE : View.GONE);
        fab.setOnClickListener(v -> choisirSignalementATraiter());
    }

    /** AlertDialog avec la liste des signalements non résolus. */
    private void choisirSignalementATraiter() {
        List<Signalement> aTraiter = new ArrayList<>();
        for (Signalement s : DataRepository.getInstance(this).getTousLesSignalements("Tous")) {
            if (!Signalement.STATUT_RESOLU.equals(s.getStatut())) aTraiter.add(s);
        }
        if (aTraiter.isEmpty()) {
            Toast.makeText(this, R.string.aucun_signalement_a_traiter, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] titres = new String[aTraiter.size()];
        for (int i = 0; i < aTraiter.size(); i++) {
            Signalement s = aTraiter.get(i);
            titres[i] = s.getTitre() + " — " + s.getBatiment() + " (" + s.getPriorite() + ")";
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.choisir_signalement)
                .setItems(titres, (dialog, position) -> {
                    Intent intent = new Intent(this, InterventionFormActivity.class);
                    intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, aTraiter.get(position).getId());
                    startActivity(intent);
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe();
    }

    /** Nouveau SELECT puis remplacement du Cursor (changeCursor ferme l'ancien). */
    private void actualiserListe() {
        adapter.changeCursor(DataRepository.getInstance(this).afficherInterventions());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        adapter.changeCursor(null); // ferme le dernier Cursor
    }
}

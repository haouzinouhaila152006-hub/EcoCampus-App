/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : ListeSignalementsActivity.java
 * Description : Liste des signalements (ListView + adaptateur personnalisé), filtre par statut
 *               (Spinner), tri via AlertDialog à liste (setItems),
 *               modification / suppression via PopupMenu et AlertDialog.
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.emsi.ecocampus.adapter.SignalementAdapter;
import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Signalement;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Comparator;

public class ListeSignalementsActivity extends BaseActivity implements SignalementAdapter.OnActionListener {

    private final ArrayList<Signalement> donnees = new ArrayList<>();
    private SignalementAdapter adapter;
    private Spinner spFiltre;
    private TextView tvCompteur;
    private int ordreTri = 0; // 0 = récents, 1 = priorité, 2 = titre

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_signalements);
        configurerToolbar(getString(Session.estAgent() ? R.string.demandes_etudiants : R.string.mes_signalements), true);

        spFiltre = findViewById(R.id.spFiltreStatut);
        tvCompteur = findViewById(R.id.tvCompteur);
        ListView lvSignalements = findViewById(R.id.lvSignalements);
        TextView tvVide = findViewById(R.id.tvVide);
        if (!Session.estAgent()) tvVide.setText(R.string.liste_vide_etudiant);
        lvSignalements.setEmptyView(tvVide);
        FloatingActionButton fabAjouter = findViewById(R.id.fabAjouter);

        // Spinner de filtre
        ArrayAdapter<CharSequence> filtreAdapter = ArrayAdapter.createFromResource(this,
                R.array.filtres_statut, android.R.layout.simple_spinner_item);
        filtreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltre.setAdapter(filtreAdapter);
        // Filtre transmis par l'accueil (clic sur un compteur)
        String filtreInitial = getIntent().getStringExtra(Session.EXTRA_FILTRE_STATUT);
        if (filtreInitial != null) {
            int index = filtreAdapter.getPosition(filtreInitial);
            if (index >= 0) spFiltre.setSelection(index);
        }
        spFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualiserListe();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // ListView + adaptateur personnalisé
        // Agent : consultation des demandes (pas de modification), avec le nom de l'auteur
        adapter = new SignalementAdapter(this, donnees, this, !Session.estAgent());
        lvSignalements.setAdapter(adapter);
        lvSignalements.setOnItemClickListener((parent, view, position, id) -> {
            Signalement s = donnees.get(position);
            Intent intent = new Intent(this, DetailSignalementActivity.class);
            intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, s.getId());
            startActivity(intent);
        });

        fabAjouter.setVisibility(Session.estAgent() ? View.GONE : View.VISIBLE);
        fabAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(this, SignalementFormActivity.class);
            intent.putExtra(Session.EXTRA_NOM, Session.nom);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe(); // reflète les ajouts / modifications faits dans le formulaire
    }

    private void actualiserListe() {
        String filtre = spFiltre.getSelectedItem() == null ? "Tous" : spFiltre.getSelectedItem().toString();
        donnees.clear();
        donnees.addAll(DataRepository.getInstance(this).getSignalementsParStatut(filtre));
        trier();
        adapter.notifyDataSetChanged();
        tvCompteur.setText(getResources().getQuantityString(R.plurals.nb_signalements, donnees.size(), donnees.size()));
    }

    // ----------------------------------------------------------- Tri (AlertDialog avec liste)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);             // menu commun (À propos, Déconnexion…)
        getMenuInflater().inflate(R.menu.menu_liste, menu); // + action Trier
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_trier) {
            String[] choix = getResources().getStringArray(R.array.choix_tri);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.trier_titre)
                    .setItems(choix, (dialog, position) -> {
                        ordreTri = position;
                        actualiserListe();
                        Toast.makeText(this, choix[position], Toast.LENGTH_SHORT).show();
                    })
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void trier() {
        if (ordreTri == 1) {
            donnees.sort(Comparator.comparingInt(s -> rangPriorite(s.getPriorite())));
        } else if (ordreTri == 2) {
            donnees.sort((a, b) -> a.getTitre().compareToIgnoreCase(b.getTitre()));
        } // ordreTri == 0 : ordre de la requête SQL (ORDER BY id DESC)
    }

    private static int rangPriorite(String priorite) {
        if ("Haute".equals(priorite)) return 0;
        if ("Moyenne".equals(priorite)) return 1;
        return 2;
    }

    // ----------------------------------------------------------- Actions du PopupMenu
    @Override
    public void onModifier(Signalement s) {
        Intent intent = new Intent(this, SignalementFormActivity.class);
        intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, s.getId());
        startActivity(intent);
    }

    @Override
    public void onSupprimer(Signalement s) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer)
                .setMessage(getString(R.string.supprimer_confirmation, s.getTitre()))
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    DataRepository.getInstance(this).supprimerSignalement(s.getId());
                    actualiserListe();
                    Toast.makeText(this, R.string.signalement_supprime, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}

/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : ListeSignalementsActivity.java
 * Description : Liste des signalements (ListView + adaptateur personnalisé), filtre par statut
 *               (Spinner), modification / suppression via PopupMenu et AlertDialog.
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.os.Bundle;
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

public class ListeSignalementsActivity extends BaseActivity implements SignalementAdapter.OnActionListener {

    private final ArrayList<Signalement> donnees = new ArrayList<>();
    private SignalementAdapter adapter;
    private Spinner spFiltre;
    private TextView tvCompteur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_signalements);
        configurerToolbar(getString(R.string.titre_signalements), true);

        spFiltre = findViewById(R.id.spFiltreStatut);
        tvCompteur = findViewById(R.id.tvCompteur);
        ListView lvSignalements = findViewById(R.id.lvSignalements);
        lvSignalements.setEmptyView(findViewById(R.id.tvVide));
        FloatingActionButton fabAjouter = findViewById(R.id.fabAjouter);

        // Spinner de filtre
        ArrayAdapter<CharSequence> filtreAdapter = ArrayAdapter.createFromResource(this,
                R.array.filtres_statut, android.R.layout.simple_spinner_item);
        filtreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltre.setAdapter(filtreAdapter);
        spFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualiserListe();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // ListView + adaptateur personnalisé
        adapter = new SignalementAdapter(this, donnees, this);
        lvSignalements.setAdapter(adapter);
        lvSignalements.setOnItemClickListener((parent, view, position, id) -> {
            Signalement s = donnees.get(position);
            Intent intent = new Intent(this, DetailSignalementActivity.class);
            intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, s.getId());
            startActivity(intent);
        });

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
        donnees.addAll(DataRepository.getInstance().getSignalementsParStatut(filtre));
        adapter.notifyDataSetChanged();
        tvCompteur.setText(getResources().getQuantityString(R.plurals.nb_signalements, donnees.size(), donnees.size()));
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
                    DataRepository.getInstance().supprimerSignalement(s.getId());
                    actualiserListe();
                    Toast.makeText(this, R.string.signalement_supprime, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}

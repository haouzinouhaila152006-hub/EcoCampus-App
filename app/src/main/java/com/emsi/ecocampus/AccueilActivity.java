/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : AccueilActivity.java
 * Description : Tableau de bord (indicateurs + accès rapides).
 *               Activité choisie pour l'étude du cycle de vie (logs dans Logcat, filtre "CycleVie").
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Signalement;

public class AccueilActivity extends BaseActivity {

    private static final String TAG = "CycleVie";

    private TextView tvOuverts, tvEnCours, tvResolus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);
        configurerToolbar(getString(R.string.app_name), false);
        Log.d(TAG, "onCreate()");

        // Récupération des données transmises par LoginActivity
        String nom = getIntent().getStringExtra(Session.EXTRA_NOM);
        String profil = getIntent().getStringExtra(Session.EXTRA_PROFIL);
        if (nom != null) Session.nom = nom;
        if (profil != null) Session.profil = profil;

        TextView tvBienvenue = findViewById(R.id.tvBienvenue);
        TextView tvProfil = findViewById(R.id.tvProfil);
        tvBienvenue.setText(getString(R.string.bonjour, Session.nom));
        tvProfil.setText(Session.profil);

        tvOuverts = findViewById(R.id.tvNbOuverts);
        tvEnCours = findViewById(R.id.tvNbEnCours);
        tvResolus = findViewById(R.id.tvNbResolus);

        Button btnNouveau = findViewById(R.id.btnNouveauSignalement);
        Button btnSignalements = findViewById(R.id.btnSignalements);
        Button btnInterventions = findViewById(R.id.btnInterventions);
        Button btnEcoInfo = findViewById(R.id.btnEcoInfo);

        btnNouveau.setOnClickListener(v -> {
            Intent intent = new Intent(this, SignalementFormActivity.class);
            intent.putExtra(Session.EXTRA_NOM, Session.nom);
            startActivity(intent);
        });
        btnSignalements.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListeSignalementsActivity.class);
            intent.putExtra(Session.EXTRA_PROFIL, Session.profil);
            startActivity(intent);
        });
        btnInterventions.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListeInterventionsActivity.class);
            intent.putExtra(Session.EXTRA_PROFIL, Session.profil);
            startActivity(intent);
        });
        btnEcoInfo.setOnClickListener(v -> startActivity(new Intent(this, EcoInfoActivity.class)));
    }

    private void actualiserIndicateurs() {
        DataRepository repo = DataRepository.getInstance();
        tvOuverts.setText(String.valueOf(repo.compterParStatut(Signalement.STATUT_OUVERT)));
        tvEnCours.setText(String.valueOf(repo.compterParStatut(Signalement.STATUT_EN_COURS)));
        tvResolus.setText(String.valueOf(repo.compterParStatut(Signalement.STATUT_RESOLU)));
    }

    // ----------------------------------------------------------- Cycle de vie
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        actualiserIndicateurs(); // les compteurs sont à jour au retour d'un autre écran
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy()");
    }
}

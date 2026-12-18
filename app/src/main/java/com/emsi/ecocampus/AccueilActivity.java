/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : AccueilActivity.java
 * Description : Tableau de bord (indicateurs + grille de cartes d'accès rapide animées).
 *               Activité choisie pour l'étude du cycle de vie (logs dans Logcat, filtre "CycleVie").
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Signalement;

public class AccueilActivity extends BaseActivity {

    private static final String TAG = "CycleVie";

    private TextView tvOuverts, tvEnCours, tvResolus;

    // Demande de la permission de notification (Android 13+)
    private final ActivityResultLauncher<String> lanceurNotif =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), accorde -> { });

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

        // Cartes d'accès rapide (grille 2 x 2)
        View carteNouveau = findViewById(R.id.carteNouveau);
        View carteSignalements = findViewById(R.id.carteSignalements);
        View carteInterventions = findViewById(R.id.carteInterventions);
        View carteEcoInfo = findViewById(R.id.carteEcoInfo);

        carteNouveau.setOnClickListener(v -> {
            Intent intent = new Intent(this, SignalementFormActivity.class);
            intent.putExtra(Session.EXTRA_NOM, Session.nom);
            startActivity(intent);
        });
        carteSignalements.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListeSignalementsActivity.class);
            intent.putExtra(Session.EXTRA_PROFIL, Session.profil);
            startActivity(intent);
        });
        carteInterventions.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListeInterventionsActivity.class);
            intent.putExtra(Session.EXTRA_PROFIL, Session.profil);
            startActivity(intent);
        });
        carteEcoInfo.setOnClickListener(v -> startActivity(new Intent(this, EcoInfoActivity.class)));

        ((TextView) findViewById(R.id.tvAvatar)).setText(Session.initiale());

        // Compteurs cliquables : ouvrent la liste filtrée sur le statut
        findViewById(R.id.carteOuverts).setOnClickListener(v -> ouvrirListe(Signalement.STATUT_OUVERT));
        findViewById(R.id.carteEnCours).setOnClickListener(v -> ouvrirListe(Signalement.STATUT_EN_COURS));
        findViewById(R.id.carteResolus).setOnClickListener(v -> ouvrirListe(Signalement.STATUT_RESOLU));

        if (Session.estAgent()) {
            // Agent technique : demandes des étudiants, interventions et qualité de l'air
            carteNouveau.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.tvTitreAcces)).setText(R.string.espace_agent);
            ((TextView) findViewById(R.id.tvCarteSignalements)).setText(R.string.demandes_etudiants);
            ((TextView) findViewById(R.id.tvSousSignalements)).setText(R.string.sous_demandes_etudiants);
        } else {
            // Étudiant / Personnel : ses propres signalements et le suivi de ses demandes
            ((TextView) findViewById(R.id.tvCarteSignalements)).setText(R.string.mes_signalements);
            ((TextView) findViewById(R.id.tvSousSignalements)).setText(R.string.sous_mes_signalements);
            ((TextView) findViewById(R.id.tvCarteInterventions)).setText(R.string.suivi_demandes);
            ((TextView) findViewById(R.id.tvSousInterventions)).setText(R.string.sous_suivi_demandes);
        }

        // Animation simple : le bandeau et les cartes apparaissent en glissant
        if (savedInstanceState == null) {
            animerEntree(findViewById(R.id.bandeau), 0);
            animerEntree(carteNouveau, 120);
            animerEntree(carteSignalements, 200);
            animerEntree(carteInterventions, 280);
            animerEntree(carteEcoInfo, 360);
        }

        NotificationHelper.creerCanal(this);
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !NotificationHelper.estAutorise(this)) {
            lanceurNotif.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void ouvrirListe(String statut) {
        Intent intent = new Intent(this, ListeSignalementsActivity.class);
        intent.putExtra(Session.EXTRA_FILTRE_STATUT, statut);
        startActivity(intent);
    }

    /** Fondu + glissement vers le haut (ViewPropertyAnimator). */
    private void animerEntree(View vue, long delai) {
        vue.setAlpha(0f);
        vue.setTranslationY(60f);
        vue.animate().alpha(1f).translationY(0f).setStartDelay(delai).setDuration(400).start();
    }

    private void actualiserIndicateurs() {
        DataRepository repo = DataRepository.getInstance(this);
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
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart()"); // retour après onStop() : l'activité existe toujours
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

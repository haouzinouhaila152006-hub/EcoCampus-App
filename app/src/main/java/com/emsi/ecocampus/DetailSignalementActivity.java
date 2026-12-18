/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : DetailSignalementActivity.java
 * Description : Détail d'un signalement, interventions liées, Intents implicites
 *               (carte, partage) et accès à la planification d'une intervention.
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.emsi.ecocampus.adapter.SignalementAdapter;
import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Intervention;
import com.emsi.ecocampus.model.Signalement;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class DetailSignalementActivity extends BaseActivity {

    private long signalementId;
    private Signalement signalement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_signalement);
        configurerToolbar(getString(R.string.titre_detail), true);

        signalementId = getIntent().getLongExtra(Session.EXTRA_SIGNALEMENT_ID, -1);

        Button btnCarte = findViewById(R.id.btnCarte);
        Button btnPartager = findViewById(R.id.btnPartager);
        Button btnPlanifier = findViewById(R.id.btnPlanifier);

        btnCarte.setOnClickListener(v -> ouvrirCarte());
        btnPartager.setOnClickListener(v -> partager());
        btnPlanifier.setOnClickListener(v -> {
            Intent intent = new Intent(this, InterventionFormActivity.class);
            intent.putExtra(Session.EXTRA_SIGNALEMENT_ID, signalement.getId());
            intent.putExtra(Session.EXTRA_NOM, signalement.getTitre());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        signalement = DataRepository.getInstance(this).getSignalement(signalementId);
        if (signalement == null) { // supprimé entre-temps
            Toast.makeText(this, R.string.signalement_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        afficher();
    }

    private void afficher() {
        ((TextView) findViewById(R.id.tvTitre)).setText(signalement.getTitre());
        ((TextView) findViewById(R.id.tvCategorie)).setText(signalement.getCategorie());
        ((TextView) findViewById(R.id.tvBatiment)).setText(signalement.getBatiment());
        ((TextView) findViewById(R.id.tvPriorite)).setText(signalement.getPriorite());
        ((TextView) findViewById(R.id.tvDate)).setText(signalement.getDate());
        ((TextView) findViewById(R.id.tvAuteur)).setText(signalement.getAuteur());
        ((TextView) findViewById(R.id.tvDescription)).setText(signalement.getDescription());

        TextView tvStatut = findViewById(R.id.tvStatut);
        tvStatut.setText(signalement.getStatut());
        GradientDrawable fond = (GradientDrawable) tvStatut.getBackground().mutate();
        fond.setColor(ContextCompat.getColor(this, SignalementAdapter.couleurStatut(signalement.getStatut())));

        ImageView ivPhoto = findViewById(R.id.ivPhoto);
        String chemin = signalement.getPhotoPath();
        if (chemin != null && new File(chemin).exists()) {
            ivPhoto.setImageBitmap(BitmapFactory.decodeFile(chemin));
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }

        // Interventions liées
        List<Intervention> liste = DataRepository.getInstance(this).getInterventionsDuSignalement(signalementId);
        TextView tvInterventions = findViewById(R.id.tvInterventions);
        if (liste.isEmpty()) {
            tvInterventions.setText(R.string.aucune_intervention);
        } else {
            StringBuilder sb = new StringBuilder();
            for (Intervention i : liste) {
                sb.append("• ").append(i.getDate()).append(" ").append(i.getHeure())
                        .append(" — ").append(i.getAgent())
                        .append(" (").append(i.getStatut()).append(")\n");
            }
            tvInterventions.setText(sb.toString().trim());
        }

        // Un signalement résolu ne peut plus recevoir d'intervention
        // Seul un agent technique planifie une intervention, et pas sur un signalement résolu
        boolean peutPlanifier = Session.estAgent()
                && !Signalement.STATUT_RESOLU.equals(signalement.getStatut());
        findViewById(R.id.btnPlanifier).setVisibility(peutPlanifier ? View.VISIBLE : View.GONE);
    }

    /** Intent implicite : ouvre le lieu dans une application de cartes. */
    private void ouvrirCarte() {
        String geo = String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)",
                signalement.getLatitude(), signalement.getLongitude(),
                signalement.getLatitude(), signalement.getLongitude(),
                Uri.encode(signalement.getBatiment()));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(geo)));
        } catch (ActivityNotFoundException e) {
            // Pas d'application de cartes : on ouvre Google Maps dans le navigateur
            String url = String.format(Locale.US, "https://maps.google.com/?q=%f,%f",
                    signalement.getLatitude(), signalement.getLongitude());
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        }
    }

    /** Intent implicite : partage du signalement. */
    private void partager() {
        String texte = getString(R.string.partage_texte, signalement.getTitre(),
                signalement.getBatiment(), signalement.getStatut(), signalement.getDescription());
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, signalement.getTitre());
        intent.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(intent, getString(R.string.partager)));
    }
}

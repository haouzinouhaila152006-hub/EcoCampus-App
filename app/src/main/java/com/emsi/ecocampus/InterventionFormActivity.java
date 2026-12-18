/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : InterventionFormActivity.java
 * Description : Planification / mise à jour d'une intervention
 *               (Spinner agent, DatePickerDialog, TimePickerDialog, RadioGroup statut, AlertDialog).
 * Responsable(s) :
 *  - Hammouchi Hafssa
 */
package com.emsi.ecocampus;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Intervention;
import com.emsi.ecocampus.model.Signalement;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Locale;

public class InterventionFormActivity extends BaseActivity {

    private Spinner spAgent;
    private RadioGroup rgStatut;
    private EditText etCommentaire;
    private Button btnDate, btnHeure;

    private String date, heure;
    private Intervention interventionEditee; // null en mode création
    private Signalement signalement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intervention_form);

        spAgent = findViewById(R.id.spAgent);
        rgStatut = findViewById(R.id.rgStatut);
        etCommentaire = findViewById(R.id.etCommentaire);
        btnDate = findViewById(R.id.btnDateIntervention);
        btnHeure = findViewById(R.id.btnHeureIntervention);
        TextView tvSignalement = findViewById(R.id.tvSignalementConcerne);
        Button btnValider = findViewById(R.id.btnValider);

        ArrayAdapter<CharSequence> agentAdapter = ArrayAdapter.createFromResource(this,
                R.array.agents, android.R.layout.simple_spinner_item);
        agentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAgent.setAdapter(agentAdapter);

        DataRepository repo = DataRepository.getInstance(this);
        long interventionId = getIntent().getLongExtra(Session.EXTRA_INTERVENTION_ID, -1);
        if (interventionId != -1) {
            interventionEditee = repo.getIntervention(interventionId);
        }

        if (interventionEditee != null) {
            configurerToolbar(getString(R.string.titre_maj_intervention), true);
            signalement = repo.getSignalement(interventionEditee.getSignalementId());
            remplir(interventionEditee);
        } else {
            configurerToolbar(getString(R.string.titre_planifier_intervention), true);
            long signalementId = getIntent().getLongExtra(Session.EXTRA_SIGNALEMENT_ID, -1);
            signalement = repo.getSignalement(signalementId);
            rgStatut.check(R.id.rbPlanifiee);
        }

        if (signalement == null) {
            Toast.makeText(this, R.string.signalement_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvSignalement.setText(getString(R.string.signalement_concerne, signalement.getTitre(), signalement.getBatiment()));

        btnDate.setOnClickListener(v -> choisirDate());
        btnHeure.setOnClickListener(v -> choisirHeure());
        btnValider.setOnClickListener(v -> valider());
    }

    private void remplir(Intervention i) {
        int index = Arrays.asList(getResources().getStringArray(R.array.agents)).indexOf(i.getAgent());
        if (index >= 0) spAgent.setSelection(index);
        date = i.getDate();
        heure = i.getHeure();
        btnDate.setText(date);
        btnHeure.setText(heure);
        etCommentaire.setText(i.getCommentaire());
        switch (i.getStatut()) {
            case Intervention.STATUT_TERMINEE: rgStatut.check(R.id.rbTerminee); break;
            case Intervention.STATUT_EN_COURS: rgStatut.check(R.id.rbEnCours); break;
            default: rgStatut.check(R.id.rbPlanifiee);
        }
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, annee, mois, jour) -> {
            date = String.format(Locale.FRANCE, "%02d/%02d/%04d", jour, mois + 1, annee);
            btnDate.setText(date);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void choisirHeure() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, h, m) -> {
            heure = String.format(Locale.FRANCE, "%02d:%02d", h, m);
            btnHeure.setText(heure);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private String statutChoisi() {
        int id = rgStatut.getCheckedRadioButtonId();
        if (id == R.id.rbTerminee) return Intervention.STATUT_TERMINEE;
        if (id == R.id.rbEnCours) return Intervention.STATUT_EN_COURS;
        return Intervention.STATUT_PLANIFIEE;
    }

    private void valider() {
        if (date == null || heure == null) {
            Toast.makeText(this, R.string.erreur_date_heure, Toast.LENGTH_SHORT).show();
            return;
        }
        String statut = statutChoisi();
        if (Intervention.STATUT_TERMINEE.equals(statut)) {
            // Confirmation : le signalement passera à "Résolu"
            new AlertDialog.Builder(this)
                    .setTitle(R.string.cloturer_titre)
                    .setMessage(R.string.cloturer_message)
                    .setPositiveButton(R.string.oui, (d, w) -> sauvegarder(statut))
                    .setNegativeButton(R.string.annuler, null)
                    .show();
        } else {
            sauvegarder(statut);
        }
    }

    private void sauvegarder(String statut) {
        Intervention i = (interventionEditee != null) ? interventionEditee : new Intervention();
        i.setSignalementId(signalement.getId());
        i.setTitreSignalement(signalement.getTitre());
        i.setAgent(spAgent.getSelectedItem().toString());
        i.setDate(date);
        i.setHeure(heure);
        i.setStatut(statut);
        i.setCommentaire(etCommentaire.getText().toString().trim());

        DataRepository repo = DataRepository.getInstance(this);
        if (interventionEditee != null) repo.modifierIntervention(i);
        else repo.ajouterIntervention(i);

        // API Notifications : prévenir du changement de statut si l'auteur l'a demandé
        if (signalement.isSuiviNotifie()) {
            NotificationHelper.notifierIntervention(this, signalement.getId(),
                    signalement.getTitre(), statut);
        }

        Toast.makeText(this, R.string.intervention_enregistree, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}

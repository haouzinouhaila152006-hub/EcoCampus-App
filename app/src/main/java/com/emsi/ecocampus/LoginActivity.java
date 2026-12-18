/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : LoginActivity.java
 * Description : Interface de connexion (saisie, validation, choix du profil,
 *               Switch pour afficher le mot de passe)
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS = "ecocampus_prefs";
    private static final String PREF_EMAIL = "email_memorise";

    private EditText etEmail, etMotDePasse;
    private RadioGroup rgProfil;
    private CheckBox cbSeSouvenir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Marges.appliquer(this);

        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        rgProfil = findViewById(R.id.rgProfil);
        cbSeSouvenir = findViewById(R.id.cbSeSouvenir);
        Button btnConnexion = findViewById(R.id.btnConnexion);

        // Pré-remplissage de l'e-mail mémorisé
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String emailMemorise = prefs.getString(PREF_EMAIL, "");
        if (!emailMemorise.isEmpty()) {
            etEmail.setText(emailMemorise);
            cbSeSouvenir.setChecked(true);
        }

        // Switch : afficher / masquer le mot de passe
        SwitchCompat swAfficherMdp = findViewById(R.id.swAfficherMdp);
        swAfficherMdp.setOnCheckedChangeListener((bouton, coche) -> {
            etMotDePasse.setTransformationMethod(coche
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            etMotDePasse.setSelection(etMotDePasse.getText().length());
        });

        // Animation simple du logo à l'ouverture
        if (savedInstanceState == null) {
            findViewById(R.id.ivLogo).setScaleX(0.6f);
            findViewById(R.id.ivLogo).setScaleY(0.6f);
            findViewById(R.id.ivLogo).animate().scaleX(1f).scaleY(1f).setDuration(500).start();
        }

        btnConnexion.setOnClickListener(v -> seConnecter());
    }

    private void seConnecter() {
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();

        // ---- Validation des saisies
        if (TextUtils.isEmpty(email)) {
            etEmail.setError(getString(R.string.erreur_champ_obligatoire));
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.erreur_email));
            etEmail.requestFocus();
            return;
        }
        if (motDePasse.length() < 6) {
            etMotDePasse.setError(getString(R.string.erreur_mot_de_passe));
            etMotDePasse.requestFocus();
            return;
        }

        String profil = rgProfil.getCheckedRadioButtonId() == R.id.rbAgent
                ? Session.PROFIL_AGENT : Session.PROFIL_ETUDIANT;

        // Nom affiché = partie avant @, première lettre en majuscule
        String nom = email.substring(0, email.indexOf('@'));
        nom = nom.substring(0, 1).toUpperCase() + nom.substring(1);

        // Mémorisation éventuelle de l'e-mail
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        if (cbSeSouvenir.isChecked()) editor.putString(PREF_EMAIL, email);
        else editor.remove(PREF_EMAIL);
        editor.apply();

        Session.enregistrer(this, nom, profil);

        Toast.makeText(this, getString(R.string.bienvenue, nom), Toast.LENGTH_SHORT).show();

        // Intent explicite + transmission de données
        Intent intent = new Intent(this, AccueilActivity.class);
        intent.putExtra(Session.EXTRA_NOM, nom);
        intent.putExtra(Session.EXTRA_PROFIL, profil);
        startActivity(intent);
        finish(); // on ne revient pas au login avec "Retour"
    }
}

/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : BaseActivity.java
 * Description : Activité mère : Toolbar, menu d'options commun (À propos, Déconnexion)
 *               et boîte de dialogue de confirmation de déconnexion.
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Session.restaurer(this); // la session survit à un redémarrage de l'application
    }

    /** À appeler après setContentView() : la vue doit inclure @layout/view_toolbar. */
    protected void configurerToolbar(String titre, boolean afficherRetour) {
        Marges.appliquer(this); // barres système + clavier
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titre);
            getSupportActionBar().setDisplayHomeAsUpEnabled(afficherRetour);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_eco_info) {
            startActivity(new Intent(this, EcoInfoActivity.class));
            return true;
        } else if (id == R.id.action_a_propos) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.a_propos_titre)
                    .setMessage(R.string.a_propos_message)
                    .setIcon(R.drawable.ic_leaf)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_deconnexion) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.deconnexion)
                .setMessage(R.string.deconnexion_confirmation)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    Session.deconnecter(this);
                    Intent intent = new Intent(this, LoginActivity.class);
                    // vide la pile d'activités : impossible de revenir en arrière
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}

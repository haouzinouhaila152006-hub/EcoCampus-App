/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : Marges.java
 * Description : Applique les marges des barres système et du clavier (Android 15+ affiche
 *               l'application bord à bord) : la page défile au-dessus du clavier.
 * Responsable(s) :
 *  - Haouzi Nouhaila
 */
package com.emsi.ecocampus;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class Marges {

    private Marges() { }

    /** À appeler après setContentView(). */
    public static void appliquer(Activity activite) {
        View racine = ((ViewGroup) activite.findViewById(android.R.id.content)).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(racine, (v, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(barres.left, barres.top, barres.right, Math.max(barres.bottom, clavier.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }
}

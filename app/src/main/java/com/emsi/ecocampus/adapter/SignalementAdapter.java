/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : SignalementAdapter.java
 * Description : Adaptateur personnalisé (ArrayAdapter) d'une ligne de signalement,
 *               avec badge de statut coloré et PopupMenu (Modifier / Supprimer).
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus.adapter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;

import com.emsi.ecocampus.R;
import com.emsi.ecocampus.model.Signalement;

import java.util.List;

public class SignalementAdapter extends ArrayAdapter<Signalement> {

    /** Actions déclenchées depuis le PopupMenu d'une ligne. */
    public interface OnActionListener {
        void onModifier(Signalement s);
        void onSupprimer(Signalement s);
    }

    private final OnActionListener listener;

    public SignalementAdapter(@NonNull Context context, @NonNull List<Signalement> donnees,
                              OnActionListener listener) {
        super(context, R.layout.item_signalement, donnees);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View ligne = convertView;
        if (ligne == null) {
            ligne = LayoutInflater.from(getContext()).inflate(R.layout.item_signalement, parent, false);
        }
        Signalement s = getItem(position);
        if (s == null) return ligne;

        ImageView ivIcone = ligne.findViewById(R.id.ivIcone);
        TextView tvTitre = ligne.findViewById(R.id.tvTitre);
        TextView tvSousTitre = ligne.findViewById(R.id.tvSousTitre);
        TextView tvDate = ligne.findViewById(R.id.tvDate);
        TextView tvStatut = ligne.findViewById(R.id.tvStatut);
        ImageButton btnPlus = ligne.findViewById(R.id.btnPlus);

        tvTitre.setText(s.getTitre());
        tvSousTitre.setText(getContext().getString(R.string.categorie_batiment, s.getCategorie(), s.getBatiment()));
        tvDate.setText(getContext().getString(R.string.date_priorite, s.getDate(), s.getPriorite()));
        tvStatut.setText(s.getStatut());

        // Couleur du badge selon le statut (le fond est une ressource <shape>)
        GradientDrawable fond = (GradientDrawable) tvStatut.getBackground().mutate();
        fond.setColor(ContextCompat.getColor(getContext(), couleurStatut(s.getStatut())));
        // Couleur de l'icône selon la priorité
        ivIcone.setColorFilter(ContextCompat.getColor(getContext(), couleurPriorite(s.getPriorite())));

        btnPlus.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(getContext(), v);
            popup.getMenuInflater().inflate(R.menu.menu_popup_signalement, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.popup_modifier) {
                    listener.onModifier(s);
                    return true;
                } else if (item.getItemId() == R.id.popup_supprimer) {
                    listener.onSupprimer(s);
                    return true;
                }
                return false;
            });
            popup.show();
        });
        return ligne;
    }

    public static int couleurStatut(String statut) {
        if (Signalement.STATUT_RESOLU.equals(statut)) return R.color.statut_resolu;
        if (Signalement.STATUT_EN_COURS.equals(statut)) return R.color.statut_en_cours;
        return R.color.statut_ouvert;
    }

    public static int couleurPriorite(String priorite) {
        if ("Haute".equals(priorite)) return R.color.statut_ouvert;
        if ("Moyenne".equals(priorite)) return R.color.statut_en_cours;
        return R.color.primary;
    }
}

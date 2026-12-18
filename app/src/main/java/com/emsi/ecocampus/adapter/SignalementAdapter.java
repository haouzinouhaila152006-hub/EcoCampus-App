/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : SignalementAdapter.java
 * Description : Adaptateur personnalisé (ArrayAdapter) d'une ligne de signalement,
 *               avec badge de statut coloré et PopupMenu (Modifier / Supprimer).
 * Responsable(s) :
 *  - Haouzi Nouhaila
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
    private final boolean modifiable; // false pour l'agent : lecture seule + nom de l'auteur

    public SignalementAdapter(@NonNull Context context, @NonNull List<Signalement> donnees,
                              OnActionListener listener, boolean modifiable) {
        super(context, R.layout.item_signalement, donnees);
        this.listener = listener;
        this.modifiable = modifiable;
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
        View vPriorite = ligne.findViewById(R.id.vPriorite);
        ligne.setClipToOutline(true); // la bande suit les coins arrondis de la carte

        tvTitre.setText(s.getTitre());
        tvSousTitre.setText(getContext().getString(R.string.categorie_batiment, s.getCategorie(), s.getBatiment()));
        String infos = getContext().getString(R.string.date_priorite, s.getDate(), s.getPriorite());
        if (!modifiable) infos = getContext().getString(R.string.par_auteur, infos, s.getAuteur());
        tvDate.setText(infos);
        btnPlus.setVisibility(modifiable ? View.VISIBLE : View.GONE);
        tvStatut.setText(s.getStatut());

        // Couleur du badge selon le statut (le fond est une ressource <shape>)
        GradientDrawable fond = (GradientDrawable) tvStatut.getBackground().mutate();
        fond.setColor(ContextCompat.getColor(getContext(), couleurStatut(s.getStatut())));
        // Icône selon la catégorie, couleur selon la priorité
        ivIcone.setImageResource(iconeCategorie(s.getCategorie()));
        int couleur = ContextCompat.getColor(getContext(), couleurPriorite(s.getPriorite()));
        ivIcone.setColorFilter(couleur);
        vPriorite.setBackgroundColor(couleur);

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

    /** Icône associée à chaque catégorie de signalement. */
    public static int iconeCategorie(String categorie) {
        if (categorie == null) return R.drawable.ic_info;
        if (categorie.startsWith("Déchets")) return R.drawable.ic_delete;
        if (categorie.startsWith("Fuite")) return R.drawable.ic_water;
        if (categorie.startsWith("Éclairage")) return R.drawable.ic_bulb;
        if (categorie.startsWith("Espaces")) return R.drawable.ic_leaf;
        if (categorie.startsWith("Pollution")) return R.drawable.ic_air;
        return R.drawable.ic_info;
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

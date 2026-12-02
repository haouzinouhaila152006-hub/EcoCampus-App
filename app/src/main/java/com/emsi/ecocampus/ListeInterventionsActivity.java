/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : ListeInterventionsActivity.java
 * Description : Suivi des interventions (ListView + ArrayAdapter simple_list_item_2 avec getView()).
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Intervention;

import java.util.ArrayList;

public class ListeInterventionsActivity extends BaseActivity {

    private final ArrayList<Intervention> donnees = new ArrayList<>();
    private ArrayAdapter<Intervention> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_interventions);
        configurerToolbar(getString(R.string.titre_interventions), true);

        ListView lv = findViewById(R.id.lvInterventions);
        lv.setEmptyView(findViewById(R.id.tvVide));

        // simple_list_item_2 : text1 = titre (via toString()), text2 rempli dans getView()
        adapter = new ArrayAdapter<Intervention>(this, android.R.layout.simple_list_item_2,
                android.R.id.text1, donnees) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                Intervention i = donnees.get(position);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                text2.setText(getString(R.string.ligne_intervention, i.getDate(), i.getHeure(),
                        i.getAgent(), i.getStatut()));
                return ligne;
            }
        };
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, InterventionFormActivity.class);
            intent.putExtra(Session.EXTRA_INTERVENTION_ID, donnees.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        donnees.clear();
        donnees.addAll(DataRepository.getInstance().getInterventions());
        adapter.notifyDataSetChanged();
    }
}

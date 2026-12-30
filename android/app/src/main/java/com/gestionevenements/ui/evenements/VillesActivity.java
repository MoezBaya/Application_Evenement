package com.gestionevenements.ui.evenements;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import com.gestionevenements.R;
import com.gestionevenements.model.Ville;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Preferences;

import java.util.ArrayList;
import java.util.List;

public class VillesActivity extends BaseActivity {

    public static final String EXTRA_VILLES = "villes";

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_villes);
        activerRetour(findViewById(R.id.barre));

        List<String> choix = new ArrayList<>();
        choix.add(getString(R.string.toutes_les_villes));
        for (Ville ville : Ville.values()) {
            choix.add(ville.libelle);
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, choix);
        ListView liste = findViewById(R.id.listeVilles);
        liste.setAdapter(adapter);
        liste.setOnItemClickListener((parent, vue, position, id) -> {
            String choisi = adapter.getItem(position);
            String nom = "";
            for (Ville ville : Ville.values()) {
                if (ville.libelle.equals(choisi)) {
                    nom = ville.name();
                }
            }
            new Preferences(this).setVille(nom);
            finish();
        });

        ((EditText) findViewById(R.id.champVille)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int debut, int n, int apres) {
            }

            @Override
            public void onTextChanged(CharSequence s, int debut, int avant, int n) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}

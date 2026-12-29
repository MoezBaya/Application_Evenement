package com.gestionevenements.ui.evenements;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import com.gestionevenements.R;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Preferences;

import java.util.ArrayList;

/** Choix de la ville parmi celles des événements. */
public class VillesActivity extends BaseActivity {

    public static final String EXTRA_VILLES = "villes";

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_villes);
        activerRetour(findViewById(R.id.barre));

        ArrayList<String> villes = getIntent().getStringArrayListExtra(EXTRA_VILLES);
        ArrayList<String> choix = new ArrayList<>();
        choix.add(getString(R.string.toutes_les_villes));
        if (villes != null) {
            choix.addAll(villes);
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, choix);
        ListView liste = findViewById(R.id.listeVilles);
        liste.setAdapter(adapter);
        liste.setOnItemClickListener((parent, vue, position, id) -> {
            String ville = adapter.getItem(position);
            new Preferences(this).setVille(
                    getString(R.string.toutes_les_villes).equals(ville) ? "" : ville);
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

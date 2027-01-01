package com.gestionevenements.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.lifecycle.ViewModelProvider;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.CompteRequete;
import com.gestionevenements.model.Compte;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Le super administrateur change les rôles et bloque les comptes. */
public class ComptesActivity extends BaseActivity {

    private static final String[] ROLES = {"UTILISATEUR", "ORGANISATEUR", "ADMIN", "SUPER_ADMIN"};

    private EvenementViewModel viewModel;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_comptes);
        activerRetour(findViewById(R.id.barre));
        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression));
        viewModel.getComptes().observe(this, this::afficher);
        viewModel.chargerComptes();
    }

    private void afficher(List<Compte> comptes) {
        String[] lignes = new String[comptes.size()];
        for (int i = 0; i < lignes.length; i++) {
            Compte c = comptes.get(i);
            lignes[i] = c.nomComplet + "\n" + c.email + "\n" + c.role
                    + (c.bloque ? " · BLOQUÉ" : "");
        }
        ListView liste = findViewById(R.id.listeComptes);
        liste.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lignes));
        liste.setOnItemClickListener(
                (parent, vue, position, id) -> choisir(comptes.get(position)));
    }

    private void choisir(Compte c) {
        String[] actions = {ROLES[0], ROLES[1], ROLES[2], ROLES[3],
                c.bloque ? "Débloquer" : "Bloquer"};
        new MaterialAlertDialogBuilder(this)
                .setTitle(c.nomComplet)
                .setItems(actions, (d, i) -> viewModel.modifierCompte(c.id, i < ROLES.length
                        ? new CompteRequete(ROLES[i], c.bloque)
                        : new CompteRequete(c.role, !c.bloque)))
                .show();
    }
}

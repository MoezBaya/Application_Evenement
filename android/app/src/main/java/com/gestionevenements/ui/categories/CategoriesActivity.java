package com.gestionevenements.ui.categories;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.model.Categorie;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.CategorieAdapter;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class CategoriesActivity extends BaseActivity {

    public static final String EXTRA_ID = "categorieId";
    public static final String EXTRA_NOM = "categorieNom";
    public static final String EXTRA_IMAGE = "categorieImage";

    // CategoriesActivity.java
    public static final String EXTRA_TYPE = "categorieType";
// fi modifier(), zid


    private EvenementViewModel viewModel;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_categories);
        activerRetour(findViewById(R.id.barre));
        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);

        CategorieAdapter adapter = new CategorieAdapter(
                R.layout.item_categorie_gestion, this::modifier, this::confirmerSuppression);
        ((RecyclerView) findViewById(R.id.liste)).setAdapter(adapter);
        observerEtat(viewModel, findViewById(R.id.progression));
        viewModel.getCategories().observe(this, liste -> {
            adapter.afficher(liste);
            findViewById(R.id.texteVide)
                    .setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });
        findViewById(R.id.boutonAjouter).setOnClickListener(
                v -> startActivity(new Intent(this, FormulaireCategorieActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.chargerCategories();
    }

    private void modifier(Categorie categorie) {
        startActivity(new Intent(this, FormulaireCategorieActivity.class)
                .putExtra(EXTRA_ID, categorie.id)
                .putExtra(EXTRA_IMAGE, categorie.imageUrl)
                .putExtra(EXTRA_TYPE, categorie.type));
    }

    private void confirmerSuppression(Categorie categorie) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.confirmer_suppression_categorie, categorie.type.toString()))
                .setPositiveButton(R.string.supprimer,
                        (d, i) -> viewModel.supprimerCategorie(categorie.id))
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}

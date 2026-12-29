package com.gestionevenements.ui.categories;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.lifecycle.ViewModelProvider;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.SelecteurImage;
import com.gestionevenements.util.Images;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;

/** Ajout ou modification d'une catégorie avec une image du téléphone. */
public class FormulaireCategorieActivity extends BaseActivity {

    private String imageUrl;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_formulaire_categorie);
        long id = getIntent().getLongExtra(CategoriesActivity.EXTRA_ID, 0);
        MaterialToolbar barre = findViewById(R.id.barre);
        activerRetour(barre);
        barre.setTitle(id == 0 ? R.string.nouvelle_categorie : R.string.modifier_categorie);

        EditText champNom = findViewById(R.id.champNomCategorie);
        ImageView apercu = findViewById(R.id.apercuImage);
        if (etat != null) {
            imageUrl = etat.getString("imageUrl");
        } else {
            champNom.setText(getIntent().getStringExtra(CategoriesActivity.EXTRA_NOM));
            imageUrl = getIntent().getStringExtra(CategoriesActivity.EXTRA_IMAGE);
        }
        Images.charger(apercu, imageUrl);

        EvenementViewModel viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonChoisirImage), findViewById(R.id.boutonEnregistrer));
        viewModel.getImageEnvoyee().observe(this, url -> {
            imageUrl = url;
            Images.charger(apercu, url);
        });
        viewModel.getTermine().observe(this, termine -> {
            if (termine) {
                finish();
            }
        });

        SelecteurImage selecteur = new SelecteurImage(this, viewModel::envoyerImage);
        findViewById(R.id.boutonChoisirImage).setOnClickListener(v -> selecteur.ouvrir());
        findViewById(R.id.boutonEnregistrer).setOnClickListener(v -> {
            if (estRempli(champNom)) {
                viewModel.enregistrerCategorie(id,
                        new CategorieRequete(texte(champNom), imageUrl));
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putString("imageUrl", imageUrl);
    }
}

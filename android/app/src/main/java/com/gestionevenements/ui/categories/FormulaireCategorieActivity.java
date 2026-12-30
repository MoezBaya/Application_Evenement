package com.gestionevenements.ui.categories;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.lifecycle.ViewModelProvider;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import com.gestionevenements.model.TypeCategorie;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.SelecteurImage;
import com.gestionevenements.util.Images;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.imageview.ShapeableImageView;

public class FormulaireCategorieActivity extends BaseActivity {

    private String imageUrl;
    private Spinner listeTypes;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_formulaire_categorie);

        long id = getIntent().getLongExtra(CategoriesActivity.EXTRA_ID, 0);

        MaterialToolbar barre = findViewById(R.id.barre);
        activerRetour(barre);
        barre.setTitle(id == 0 ? R.string.nouvelle_categorie : R.string.modifier_categorie);

        // 1. Spinner avec les valeurs de l'enum
        listeTypes = findViewById(R.id.listeTypes);
        listeTypes.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                TypeCategorie.values()));

        // 2. Sélectionner le type existant (en modification)
        TypeCategorie type = (TypeCategorie) getIntent()
                .getSerializableExtra(CategoriesActivity.EXTRA_TYPE);
        if (type != null) {
            listeTypes.setSelection(type.ordinal());
        }

        // 3. Image
        ShapeableImageView apercu = findViewById(R.id.apercuImage);
        if (etat != null) {
            imageUrl = etat.getString("imageUrl");
        } else {
            imageUrl = getIntent().getStringExtra(CategoriesActivity.EXTRA_IMAGE);
        }
        Images.charger(apercu, imageUrl);

        // 4. ViewModel
        EvenementViewModel viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonChoisirImage), findViewById(R.id.boutonEnregistrer));

        viewModel.getImageEnvoyee().observe(this, url -> {
            imageUrl = url;
            Images.charger(apercu, url);
        });
        viewModel.getTermine().observe(this, termine -> {
            if (termine) finish();
        });

        // 5. Sélecteur d'image
        SelecteurImage selecteur = new SelecteurImage(this, viewModel::envoyerImage);
        findViewById(R.id.boutonChoisirImage).setOnClickListener(v -> selecteur.ouvrir());

        // 6. Enregistrer
        findViewById(R.id.boutonEnregistrer).setOnClickListener(v -> {
            TypeCategorie typeChoisi = (TypeCategorie) listeTypes.getSelectedItem();
            if (typeChoisi == null) return;

            CategorieRequete requete = new CategorieRequete();
            requete.type = typeChoisi;
            requete.imageUrl = imageUrl;

            viewModel.enregistrerCategorie(id, requete);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putString("imageUrl", imageUrl);
    }
}

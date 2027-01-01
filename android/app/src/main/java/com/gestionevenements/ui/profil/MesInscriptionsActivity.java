package com.gestionevenements.ui.profil;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.evenements.DetailEvenementActivity;
import com.gestionevenements.ui.evenements.EvenementAdapter;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class MesInscriptionsActivity extends BaseActivity {

    private EvenementViewModel viewModel;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_liste_simple);
        MaterialToolbar barre = findViewById(R.id.barre);
        barre.setTitle(R.string.mes_inscriptions);
        activerRetour(barre);

        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);

        EvenementAdapter adapter = new EvenementAdapter(
                R.layout.item_evenement,
                e -> {
                    Intent intent = new Intent(this, DetailEvenementActivity.class);
                    intent.putExtra(Constantes.EXTRA_EVENEMENT_ID, e.id);
                    startActivity(intent);
                },
                e -> viewModel.basculerFavori(e.id, e.favori, viewModel::chargerMesInscriptions), // auClicFavori
                e -> viewModel.annulerInscription(e.id, viewModel::chargerMesInscriptions)          // auClicAnnuler
        );
        ((RecyclerView) findViewById(R.id.liste)).setAdapter(adapter);

        observerEtat(viewModel, findViewById(R.id.progression));

        viewModel.getEvenementsInscrits().observe(this, liste -> {
            adapter.afficher(liste);
            findViewById(R.id.texteVide)
                    .setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.chargerMesInscriptions();
    }
}

package com.gestionevenements.ui.evenements;

import android.os.Bundle;
import android.view.View;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.gestionevenements.R;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class ParticipantsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_liste_simple);
        MaterialToolbar barre = findViewById(R.id.barre);
        barre.setTitle(R.string.participants);
        activerRetour(barre);

        ParticipantAdapter adapter = new ParticipantAdapter();
        ((RecyclerView) findViewById(R.id.liste)).setAdapter(adapter);

        EvenementViewModel viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression));
        viewModel.getParticipants().observe(this, liste -> {
            adapter.afficher(liste);
            findViewById(R.id.texteVide)
                    .setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.chargerParticipants(
                getIntent().getLongExtra(Constantes.EXTRA_EVENEMENT_ID, 0));
    }
}

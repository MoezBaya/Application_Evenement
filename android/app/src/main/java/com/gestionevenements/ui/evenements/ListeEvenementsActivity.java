package com.gestionevenements.ui.evenements;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.gestionevenements.R;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.profil.MesInscriptionsActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ListeEvenementsActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private EvenementAdapter adapter;
    private EditText champRecherche;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_liste_evenements);
        champRecherche = findViewById(R.id.champRecherche);
        adapter = new EvenementAdapter(this::ouvrirDetail, null);
        ((RecyclerView) findViewById(R.id.liste)).setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression));
        viewModel.getEvenements().observe(this, liste -> filtrer());

        configurerMenu();
        configurerRecherche();
        configurerBoutonAjouter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.chargerEvenements();
    }

    private void configurerMenu() {
        MaterialToolbar barre = findViewById(R.id.barre);
        barre.inflateMenu(R.menu.menu_liste);
        barre.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_mes_inscriptions) {
                startActivity(new Intent(this, MesInscriptionsActivity.class));
            } else if (item.getItemId() == R.id.action_deconnexion) {
                viewModel.viderCache();
                revenirALaConnexion();
            }
            return true;
        });
    }

    private void configurerRecherche() {
        champRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int debut, int n, int apres) {
            }

            @Override
            public void onTextChanged(CharSequence s, int debut, int avant, int n) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filtrer();
            }
        });
    }

    private void configurerBoutonAjouter() {
        View bouton = findViewById(R.id.boutonAjouter);
        bouton.setVisibility(new SessionManager(this).peutCreer() ? View.VISIBLE : View.GONE);
        bouton.setOnClickListener(
                v -> startActivity(new Intent(this, FormulaireEvenementActivity.class)));
    }

    // Recherche dans le titre et le lieu
    private void filtrer() {
        List<Evenement> tous = viewModel.getEvenements().getValue();
        if (tous == null) {
            return;
        }
        String mot = texte(champRecherche).toLowerCase(Locale.FRANCE);
        List<Evenement> resultat = new ArrayList<>();
        for (Evenement e : tous) {
            if ((e.titre + " " + e.lieu).toLowerCase(Locale.FRANCE).contains(mot)) {
                resultat.add(e);
            }
        }
        adapter.afficher(resultat);
        findViewById(R.id.texteVide)
                .setVisibility(resultat.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void ouvrirDetail(Evenement evenement) {
        Intent intent = new Intent(this, DetailEvenementActivity.class);
        intent.putExtra(Constantes.EXTRA_EVENEMENT_ID, evenement.id);
        startActivity(intent);
    }
}

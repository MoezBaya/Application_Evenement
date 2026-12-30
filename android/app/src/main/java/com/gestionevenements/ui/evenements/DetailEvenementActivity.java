package com.gestionevenements.ui.evenements;

import android.widget.ImageButton;
import com.gestionevenements.util.Images;
import com.gestionevenements.util.Preferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import com.gestionevenements.R;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DetailEvenementActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private long evenementId;
    private MaterialButton boutonInscription;


    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_detail_evenement);
        findViewById(R.id.boutonRetour).setOnClickListener(v -> finish());
        evenementId = getIntent().getLongExtra(Constantes.EXTRA_EVENEMENT_ID, 0);
        boutonInscription = findViewById(R.id.boutonInscription);

        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression), boutonInscription,
                findViewById(R.id.boutonSupprimer));
        viewModel.getEvenement().observe(this, this::afficher);
        viewModel.getTermine().observe(this, termine -> {
            if (termine) {
                finish();
            }
        });
        configurerBoutons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.chargerDetail(evenementId);
    }

    private void configurerBoutons() {
        findViewById(R.id.boutonModifier)
                .setOnClickListener(v -> ouvrir(FormulaireEvenementActivity.class));
        findViewById(R.id.boutonParticipants)
                .setOnClickListener(v -> ouvrir(ParticipantsActivity.class));
        findViewById(R.id.boutonSupprimer).setOnClickListener(v -> confirmerSuppression());
    }

    private void afficher(Evenement e) {
        findViewById(R.id.contenu).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.texteTitre)).setText(e.titre);
        ((TextView) findViewById(R.id.texteDescription)).setText(e.description);
        ((TextView) findViewById(R.id.texteBadge)).setText(e.categorieNom);
        ((TextView) findViewById(R.id.texteInfos)).setText(String.join("\n",
                e.lieu,
                getString(R.string.format_periode,
                        FormatDate.lisible(e.dateDebut), FormatDate.lisible(e.dateFin)),
                getString(R.string.format_organisateur, e.organisateurNom),
                getString(R.string.format_places, e.placesRestantes, e.capacite)));
        Images.charger(findViewById(R.id.image), e.imageUrl);
        configurerFavori(e);
        findViewById(R.id.boutonPartager).setOnClickListener(v -> partager(e));
        afficherActions(e);
    }

    private void configurerFavori(Evenement e) {
        ImageButton bouton = findViewById(R.id.boutonFavori);
        bouton.setImageResource(e.favori ? R.drawable.ic_coeur_plein : R.drawable.ic_coeur);
        bouton.setOnClickListener(v -> viewModel.basculerFavori(
                e.id, e.favori, () -> viewModel.chargerDetail(e.id)));
    }

    private void partager(Evenement e) {
        String message = String.join("\n", e.titre, FormatDate.lisible(e.dateDebut), e.lieu);
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, message), getString(R.string.partager)));
    }

    // Les boutons dépendent de l'inscription et du rôle
    private void afficherActions(Evenement e) {
        boolean complet = !e.inscrit && e.placesRestantes <= 0;
        boutonInscription.setText(e.inscrit ? R.string.annuler_inscription
                : complet ? R.string.complet : R.string.sinscrire);
        boutonInscription.setEnabled(!complet);

        boutonInscription.setOnClickListener(v -> {
            if (e.inscrit) {
                viewModel.annulerInscription(e.id, () -> viewModel.chargerDetail(e.id));
            } else {
                viewModel.sinscrire(e.id);
            }
        });
        int visibilite = new SessionManager(this).peutGerer(e.organisateurId)
                ? View.VISIBLE : View.GONE;
        findViewById(R.id.boutonModifier).setVisibility(visibilite);
        findViewById(R.id.boutonSupprimer).setVisibility(visibilite);
        findViewById(R.id.boutonParticipants).setVisibility(visibilite);
    }

    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.confirmer_suppression)
                .setPositiveButton(R.string.supprimer,
                        (d, i) -> viewModel.supprimer(evenementId))
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void ouvrir(Class<?> ecran) {
        Intent intent = new Intent(this, ecran);
        intent.putExtra(Constantes.EXTRA_EVENEMENT_ID, evenementId);
        startActivity(intent);
    }
}

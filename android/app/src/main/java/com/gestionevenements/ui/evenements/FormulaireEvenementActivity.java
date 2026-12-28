package com.gestionevenements.ui.evenements;

import com.gestionevenements.ui.SelecteurImage;
import com.gestionevenements.util.Images;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;
import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.EvenementRequete;
import com.gestionevenements.model.Categorie;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import java.time.LocalDateTime;
import java.util.List;

public class FormulaireEvenementActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private long evenementId;
    private EditText champTitre, champDescription, champLieu, champCapacite;
    private String imageUrl;
    private SelecteurImage selecteur;
    private Spinner listeCategories;
    private LocalDateTime dateDebut, dateFin;
    private long categorieChoisie;
    private boolean dejaRempli;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_formulaire_evenement);
        evenementId = getIntent().getLongExtra(Constantes.EXTRA_EVENEMENT_ID, 0);
        lierVues();
        restaurer(etat);

        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression),
                findViewById(R.id.boutonEnregistrer), findViewById(R.id.boutonChoisirImage));
        viewModel.getImageEnvoyee().observe(this, url -> {
            imageUrl = url;
            afficherImage();
        });
        selecteur = new SelecteurImage(this, viewModel::envoyerImage);
        findViewById(R.id.boutonChoisirImage).setOnClickListener(v -> selecteur.ouvrir());
        afficherImage();
        viewModel.getCategories().observe(this, this::afficherCategories);
        viewModel.getEvenement().observe(this, this::remplir);
        viewModel.getTermine().observe(this, termine -> {
            if (termine) {
                finish();
            }
        });

        viewModel.chargerCategories();
        if (evenementId != 0 && !dejaRempli) {
            viewModel.chargerDetail(evenementId);
        }
    }

    private void lierVues() {
        MaterialToolbar barre = findViewById(R.id.barre);
        activerRetour(barre);
        if (evenementId != 0) {
            barre.setTitle(R.string.modifier_evenement);
        }
        champTitre = findViewById(R.id.champTitre);
        champDescription = findViewById(R.id.champDescription);
        champLieu = findViewById(R.id.champLieu);
        champCapacite = findViewById(R.id.champCapacite);
        listeCategories = findViewById(R.id.listeCategories);

        findViewById(R.id.boutonDateDebut).setOnClickListener(v ->
                SelecteurDateHeure.choisir(this, dateDebut, date -> {
                    dateDebut = date;
                    afficherDates();
                }));
        findViewById(R.id.boutonDateFin).setOnClickListener(v ->
                SelecteurDateHeure.choisir(this, dateFin, date -> {
                    dateFin = date;
                    afficherDates();
                }));
        findViewById(R.id.boutonEnregistrer).setOnClickListener(v -> enregistrer());
    }

    // Les champs texte sont conservés par Android, pas les variables
    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putSerializable("dateDebut", dateDebut);
        etat.putSerializable("dateFin", dateFin);
        etat.putBoolean("dejaRempli", dejaRempli);
        etat.putString("imageUrl", imageUrl);
        Categorie categorie = (Categorie) listeCategories.getSelectedItem();
        etat.putLong("categorie", categorie != null ? categorie.id : categorieChoisie);
    }

    private void restaurer(Bundle etat) {
        if (etat != null) {
            dateDebut = (LocalDateTime) etat.getSerializable("dateDebut");
            dateFin = (LocalDateTime) etat.getSerializable("dateFin");
            dejaRempli = etat.getBoolean("dejaRempli");
            imageUrl = etat.getString("imageUrl");
            categorieChoisie = etat.getLong("categorie");
            afficherDates();
        }
    }

    private void afficherImage() {
        Images.charger(findViewById(R.id.apercuImage), imageUrl);
    }

    private void afficherDates() {
        if (dateDebut != null) {
            ((Button) findViewById(R.id.boutonDateDebut)).setText(FormatDate.lisible(dateDebut));
        }
        if (dateFin != null) {
            ((Button) findViewById(R.id.boutonDateFin)).setText(FormatDate.lisible(dateFin));
        }
    }

    private void afficherCategories(List<Categorie> categories) {
        listeCategories.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));
        selectionnerCategorie();
    }

    private void selectionnerCategorie() {
        for (int i = 0; i < listeCategories.getCount(); i++) {
            Categorie categorie = (Categorie) listeCategories.getItemAtPosition(i);
            if (categorie.id == categorieChoisie) {
                listeCategories.setSelection(i);
            }
        }
    }

    // Mode modification : pré-remplit le formulaire une seule fois
    private void remplir(Evenement e) {
        if (dejaRempli) {
            return;
        }
        dejaRempli = true;
        champTitre.setText(e.titre);
        champDescription.setText(e.description);
        champLieu.setText(e.lieu);
        champCapacite.setText(String.valueOf(e.capacite));
        imageUrl = e.imageUrl;
        afficherImage();
        dateDebut = LocalDateTime.parse(e.dateDebut);
        dateFin = LocalDateTime.parse(e.dateFin);
        categorieChoisie = e.categorieId;
        afficherDates();
        selectionnerCategorie();
    }

    private void enregistrer() {
        // En modification, ne rien envoyer tant que l'événement n'est pas chargé
        if ((evenementId != 0 && !dejaRempli) || !formulaireValide()) {
            return;
        }
        EvenementRequete requete = new EvenementRequete();
        requete.titre = texte(champTitre);
        requete.description = texte(champDescription);
        requete.lieu = texte(champLieu);
        requete.dateDebut = dateDebut.toString();
        requete.dateFin = dateFin.toString();
        requete.capacite = Integer.parseInt(texte(champCapacite));
        requete.categorieId = ((Categorie) listeCategories.getSelectedItem()).id;
        requete.imageUrl = imageUrl;
        viewModel.enregistrer(evenementId, requete);
    }

    private boolean formulaireValide() {
        if (!(estRempli(champTitre) & estRempli(champDescription)
                & estRempli(champLieu) & estRempli(champCapacite))) {
            return false;
        }
        if (texte(champCapacite).matches("0+")) {
            champCapacite.setError(getString(R.string.capacite_invalide));
            return false;
        }
        if (dateDebut == null || dateFin == null || !dateFin.isAfter(dateDebut)) {
            Toast.makeText(this, R.string.dates_invalides, Toast.LENGTH_LONG).show();
            return false;
        }
        if (listeCategories.getSelectedItem() == null) {
            Toast.makeText(this, R.string.categorie_manquante, Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}

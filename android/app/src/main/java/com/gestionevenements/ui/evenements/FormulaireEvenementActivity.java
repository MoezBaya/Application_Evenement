package com.gestionevenements.ui.evenements;

import com.gestionevenements.model.Seance;
import com.gestionevenements.model.Tarif;
import android.widget.TextView;
import java.util.ArrayList;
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
import com.gestionevenements.model.Ville;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.SelecteurImage;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.Images;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.time.LocalDateTime;
import java.util.List;

public class FormulaireEvenementActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private long evenementId;
    private EditText champTitre, champDescription, champCapacite;
    private Spinner listeTypes, listeVille;
    private EditText champTarifs, champMax, champRemise;
    private final ArrayList<String> photos = new ArrayList<>();
    private final ArrayList<String> autresDates = new ArrayList<>();
    private SelecteurImage selecteur;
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
            // Ignorer la valeur déjà reçue après une rotation
            if (!photos.contains(url) && photos.size() < 6) {
                photos.add(url);
            }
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
        champCapacite = findViewById(R.id.champCapacite);
        champTarifs = findViewById(R.id.champTarifs);
        champMax = findViewById(R.id.champMax);
        champRemise = findViewById(R.id.champRemise);
        findViewById(R.id.boutonAjouterDate).setOnClickListener(v ->
                SelecteurDateHeure.choisir(this, dateDebut, date -> {
                    if (!autresDates.contains(date.toString()) && autresDates.size() < 30) {
                        autresDates.add(date.toString());
                    }
                    afficherAutresDates();
                }));
        findViewById(R.id.boutonViderDates).setOnClickListener(v -> {
            autresDates.clear();
            afficherAutresDates();
        });
        findViewById(R.id.boutonViderPhotos).setOnClickListener(v -> {
            photos.clear();
            afficherImage();
        });
        listeTypes = findViewById(R.id.listeTypes);


        listeVille = findViewById(R.id.listeWilayas);
        listeVille.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Ville.values()));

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

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putSerializable("dateDebut", dateDebut);
        etat.putSerializable("dateFin", dateFin);
        etat.putBoolean("dejaRempli", dejaRempli);
        etat.putStringArrayList("photos", photos);
        etat.putStringArrayList("autresDates", autresDates);
        Categorie categorie = (Categorie) listeTypes.getSelectedItem();
        etat.putLong("categorie", categorie != null ? categorie.id : categorieChoisie);
    }

    private void restaurer(Bundle etat) {
        if (etat != null) {
            dateDebut = (LocalDateTime) etat.getSerializable("dateDebut");
            dateFin = (LocalDateTime) etat.getSerializable("dateFin");
            dejaRempli = etat.getBoolean("dejaRempli");
            photos.addAll(etat.getStringArrayList("photos"));
            autresDates.addAll(etat.getStringArrayList("autresDates"));
            afficherAutresDates();
            categorieChoisie = etat.getLong("categorie");
            afficherDates();
        }
    }

    private void afficherImage() {
        Images.charger(findViewById(R.id.apercuImage),
                photos.isEmpty() ? null : photos.get(photos.size() - 1));
        ((TextView) findViewById(R.id.textePhotos)).setText(photos.size() + " / 6 photo(s)");
    }

    private void afficherAutresDates() {
        List<String> lignes = new ArrayList<>();
        for (String date : autresDates) {
            lignes.add("+ " + FormatDate.lisible(date));
        }
        ((TextView) findViewById(R.id.texteAutresDates)).setText(String.join("\n", lignes));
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
        if (categories == null || categories.isEmpty()) {
            Toast.makeText(this, "❌ 0 catégorie reçue", Toast.LENGTH_LONG).show();
            return;
        }
        listeTypes.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));
        selectionnerCategorie();
    }

    private void selectionnerCategorie() {
        for (int i = 0; i < listeTypes.getCount(); i++) {
            Categorie categorie = (Categorie) listeTypes.getItemAtPosition(i);
            if (categorie.id == categorieChoisie) {
                listeTypes.setSelection(i);
                return;
            }
        }
    }

    private void remplir(Evenement e) {
        if (dejaRempli) {
            return;
        }
        dejaRempli = true;
        champTitre.setText(e.titre);
        champDescription.setText(e.description);
        champCapacite.setText(String.valueOf(e.capacite));
        if (e.ville != null) {
            listeVille.setSelection(e.ville.ordinal());
        }
        photos.clear();
        photos.addAll(e.imageUrls);
        autresDates.clear();
        for (Seance seance : e.seances) {
            if (!seance.date.equals(e.dateDebut)) {
                autresDates.add(seance.date);
            }
        }
        afficherAutresDates();
        List<String> lignes = new ArrayList<>();
        for (Tarif t : e.tarifs) {
            lignes.add(t.libelle + " = " + new java.math.BigDecimal(String.valueOf(t.prix))
                    .stripTrailingZeros().toPlainString());
        }
        champTarifs.setText(String.join("\n", lignes));
        champMax.setText(e.maxParCommande == null ? "" : String.valueOf(e.maxParCommande));
        champRemise.setText(e.remise == null ? "" : String.valueOf(e.remise));
        afficherImage();
        dateDebut = LocalDateTime.parse(e.dateDebut);
        dateFin = LocalDateTime.parse(e.dateFin);
        categorieChoisie = e.categorieId;
        afficherDates();
        selectionnerCategorie();
    }

    private void enregistrer() {
        if ((evenementId != 0 && !dejaRempli) || !formulaireValide()) {
            return;
        }
        EvenementRequete requete = new EvenementRequete();
        requete.titre = texte(champTitre);
        requete.description = texte(champDescription);
        requete.dateDebut = dateDebut.toString();
        requete.dateFin = dateFin.toString();
        requete.capacite = Integer.parseInt(texte(champCapacite));
        requete.categorieId = ((Categorie) listeTypes.getSelectedItem()).id;
        requete.imageUrls = photos;
        requete.imageUrl = photos.isEmpty() ? null : photos.get(0);
        requete.autresDates = autresDates;
        requete.tarifs = lireTarifs();
        requete.maxParCommande = entier(champMax);
        requete.remise = entier(champRemise);
        requete.ville = (Ville) listeVille.getSelectedItem();
        viewModel.enregistrer(evenementId, requete);
    }

    private Integer entier(EditText champ) {
        return texte(champ).isEmpty() ? null : Integer.valueOf(texte(champ));
    }

    // Une ligne par catégorie : "Adulte = 35". Retourne null si une ligne est fausse.
    private List<Tarif> lireTarifs() {
        List<Tarif> tarifs = new ArrayList<>();
        for (String ligne : texte(champTarifs).split("\n")) {
            if (ligne.trim().isEmpty()) {
                continue;
            }
            String[] parties = ligne.split("=");
            try {
                double prix = Double.parseDouble(parties[1].trim().replace(',', '.'));
                if (parties.length != 2 || parties[0].trim().isEmpty() || !(prix >= 0)) {
                    return null;
                }
                tarifs.add(new Tarif(parties[0].trim(), prix));
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                return null;
            }
        }
        return tarifs;
    }

    private boolean formulaireValide() {
        if (lireTarifs() == null) {
            champTarifs.setError(getString(R.string.tarifs_invalides));
            return false;
        }
        if (!(estRempli(champTitre) & estRempli(champDescription)
                & estRempli(champCapacite))) {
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
        if (listeTypes.getSelectedItem() == null) {
            Toast.makeText(this, R.string.categorie_manquante, Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}

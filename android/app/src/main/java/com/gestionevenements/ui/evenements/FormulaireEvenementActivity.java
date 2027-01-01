package com.gestionevenements.ui.evenements;

import com.gestionevenements.model.Seance;
import com.gestionevenements.model.Tarif;
import android.widget.TextView;
import java.util.ArrayList;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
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
    private EditText champTitre, champDescription;
    private Spinner listeTypes, listeVille;
    private Spinner listeCapacite, listeMax, listeRemise;
    private static final String TARIF_UNIQUE = "Tarif unique";
    private static final String[] BILLETS = {"Les tout-petits · 0 à 2 ans",
            "Enfants · 3 à 16 ans", "Adultes · 17 ans et plus", TARIF_UNIQUE};
    private final List<CheckBox> casesTarifs = new ArrayList<>();
    private final List<EditText> prixTarifs = new ArrayList<>();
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
        listeCapacite = findViewById(R.id.listeCapacite);
        listeMax = findViewById(R.id.listeMax);
        listeRemise = findViewById(R.id.listeRemise);
        choix(listeCapacite, 100, null, 10, 20, 30, 50, 75, 100, 150, 200, 300, 500, 1000, 2000, 5000);
        choix(listeMax, 0, "Sans limite", 0, 1, 2, 3, 4, 5, 6, 8, 10, 15, 20);
        choix(listeRemise, 0, "Aucune", 0, 10, 20, 30, 40, 50, 60, 70);
        for (String libelle : BILLETS) {
            ajouterLigneTarif(libelle);
        }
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
        etat.putInt("capacite", valeur(listeCapacite));
        etat.putInt("max", valeur(listeMax));
        etat.putInt("remise", valeur(listeRemise));
        ArrayList<String> libelles = new ArrayList<>();
        ArrayList<String> montants = new ArrayList<>();
        for (int i = 0; i < casesTarifs.size(); i++) {
            if (casesTarifs.get(i).isChecked()) {
                libelles.add(casesTarifs.get(i).getText().toString());
                montants.add(texte(prixTarifs.get(i)));
            }
        }
        etat.putStringArrayList("libelles", libelles);
        etat.putStringArrayList("montants", montants);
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
            selectionner(listeCapacite, etat.getInt("capacite"));
            selectionner(listeMax, etat.getInt("max"));
            selectionner(listeRemise, etat.getInt("remise"));
            ArrayList<String> libelles = etat.getStringArrayList("libelles");
            ArrayList<String> montants = etat.getStringArrayList("montants");
            for (int i = 0; i < libelles.size(); i++) {
                cocher(libelles.get(i), montants.get(i));
            }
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
        selectionner(listeCapacite, e.capacite);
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
        for (Tarif t : e.tarifs) {
            cocher(t.libelle, String.valueOf(Math.round(t.prix)));
        }
        selectionner(listeMax, e.maxParCommande == null ? 0 : e.maxParCommande);
        selectionner(listeRemise, e.remise == null ? 0 : e.remise);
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
        requete.capacite = valeur(listeCapacite);
        requete.categorieId = ((Categorie) listeTypes.getSelectedItem()).id;
        requete.imageUrls = photos;
        requete.imageUrl = photos.isEmpty() ? null : photos.get(0);
        requete.autresDates = autresDates;
        requete.tarifs = lireTarifs();
        requete.maxParCommande = valeur(listeMax) == 0 ? null : valeur(listeMax);
        requete.remise = valeur(listeRemise);
        requete.ville = (Ville) listeVille.getSelectedItem();
        viewModel.enregistrer(evenementId, requete);
    }

    // Une option de liste déroulante : un nombre et son texte
    private static final class Option {
        final int valeur;
        final String texte;

        Option(int valeur, String texte) {
            this.valeur = valeur;
            this.texte = texte;
        }

        @Override
        public String toString() {
            return texte;
        }
    }

    // texteZero remplace "0" (Sans limite, Aucune)
    private void choix(Spinner liste, int defaut, String texteZero, int... valeurs) {
        ArrayAdapter<Option> options =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item);
        for (int v : valeurs) {
            options.add(new Option(v, v == 0 && texteZero != null ? texteZero : String.valueOf(v)));
        }
        liste.setAdapter(options);
        selectionner(liste, defaut);
    }

    @SuppressWarnings("unchecked")
    private void selectionner(Spinner liste, int valeur) {
        ArrayAdapter<Option> options = (ArrayAdapter<Option>) liste.getAdapter();
        for (int i = 0; i < options.getCount(); i++) {
            if (options.getItem(i).valeur == valeur) {
                liste.setSelection(i);
                return;
            }
        }
        // Ancienne valeur absente de la liste : on l'ajoute
        options.add(new Option(valeur, String.valueOf(valeur)));
        liste.setSelection(options.getCount() - 1);
    }

    private int valeur(Spinner liste) {
        return ((Option) liste.getSelectedItem()).valeur;
    }

    private void ajouterLigneTarif(String libelle) {
        LinearLayout liste = findViewById(R.id.listeBilletsForm);
        View ligne = getLayoutInflater().inflate(R.layout.ligne_tarif, liste, false);
        CheckBox coche = ligne.findViewById(R.id.caseTarif);
        EditText prix = ligne.findViewById(R.id.prixTarif);
        // Les lignes partagent les mêmes ids : ne pas laisser Android restaurer leur état
        coche.setSaveEnabled(false);
        prix.setSaveEnabled(false);
        coche.setText(libelle);
        coche.setOnCheckedChangeListener((bouton, cochee) -> {
            prix.setEnabled(cochee);
            if (cochee) {
                decocherIncompatibles(libelle.equals(TARIF_UNIQUE));
            }
        });
        casesTarifs.add(coche);
        prixTarifs.add(prix);
        liste.addView(ligne);
    }

    // "Tarif unique" ne se combine pas avec les catégories d'âge
    private void decocherIncompatibles(boolean uniqueCoche) {
        for (CheckBox autre : casesTarifs) {
            if (autre.getText().toString().equals(TARIF_UNIQUE) != uniqueCoche) {
                autre.setChecked(false);
            }
        }
    }

    private void cocher(String libelle, String montant) {
        int position = -1;
        for (int i = 0; i < casesTarifs.size(); i++) {
            if (casesTarifs.get(i).getText().toString().equals(libelle)) {
                position = i;
            }
        }
        // Catégorie saisie dans une ancienne version
        if (position < 0) {
            ajouterLigneTarif(libelle);
            position = casesTarifs.size() - 1;
        }
        prixTarifs.get(position).setText(montant);
        casesTarifs.get(position).setChecked(true);
    }

    // Les catégories cochées avec leur prix
    private List<Tarif> lireTarifs() {
        List<Tarif> tarifs = new ArrayList<>();
        for (int i = 0; i < casesTarifs.size(); i++) {
            if (casesTarifs.get(i).isChecked()) {
                tarifs.add(new Tarif(casesTarifs.get(i).getText().toString(),
                        Integer.parseInt(texte(prixTarifs.get(i)))));
            }
        }
        return tarifs;
    }

    private boolean formulaireValide() {
        for (int i = 0; i < casesTarifs.size(); i++) {
            if (casesTarifs.get(i).isChecked() && !estRempli(prixTarifs.get(i))) {
                return false;
            }
        }
        if (!(estRempli(champTitre) & estRempli(champDescription))) {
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

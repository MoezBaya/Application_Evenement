package com.gestionevenements.ui.evenements;

import com.gestionevenements.ui.ComptesActivity;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.model.Seance;
import com.gestionevenements.ui.Annulation;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.model.Categorie;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.model.Ville;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.ui.CategorieAdapter;
import com.gestionevenements.ui.categories.CategoriesActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.Preferences;
import com.gestionevenements.util.SessionManager;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ListeEvenementsActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private Preferences preferences;
    private BottomNavigationView navigation;
    private EditText champRecherche;
    private EvenementAdapter top, tous, resultats, favoris;
    private BilletAdapter billets;
    private boolean voirExpires;
    private CategorieAdapter categoriesAccueil, categoriesRecherche;

    private Categorie categorie;
    private LocalDate date;
    private boolean triPopularite;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_liste_evenements);
        preferences = new Preferences(this);
        navigation = findViewById(R.id.navigation);
        champRecherche = findViewById(R.id.champRecherche);
        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression));

        configurerListes();
        configurerRecherche();
        configurerProfil();
        findViewById(R.id.boutonVille).setOnClickListener(v -> choisirVille());
        findViewById(R.id.barreRechercheAccueil).setOnClickListener(
                v -> navigation.setSelectedItemId(R.id.onglet_recherche));
        findViewById(R.id.lienVoirTout).setOnClickListener(
                v -> navigation.setSelectedItemId(R.id.onglet_recherche));
        navigation.setOnItemSelectedListener(item -> {
            afficherOnglet(item.getItemId());
            return true;
        });
        afficherOnglet(navigation.getSelectedItemId());

        viewModel.getEvenements().observe(this, liste -> rafraichir());
        viewModel.getInscriptions().observe(this, liste -> afficherBillets());
        findViewById(R.id.boutonAVenir).setOnClickListener(v -> choisirBillets(false));
        findViewById(R.id.boutonExpires).setOnClickListener(v -> choisirBillets(true));
        findViewById(R.id.boutonRafraichir).setOnClickListener(
                v -> viewModel.chargerMesInscriptions());
        choisirBillets(false);
        viewModel.getCategories().observe(this, liste -> {
            categoriesAccueil.afficher(liste);
            categoriesRecherche.afficher(liste);
        });
    }

    // Après une rotation, l'onglet sélectionné est restauré après onCreate
    @Override
    protected void onPostCreate(Bundle etat) {
        super.onPostCreate(etat);
        afficherOnglet(navigation.getSelectedItemId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.chargerEvenements();
        viewModel.chargerCategories();
        viewModel.chargerMesInscriptions();
    }

    private EvenementAdapter lier(int vue, int disposition) {
        EvenementAdapter adapter = new EvenementAdapter(disposition, this::ouvrirDetail,
                e -> viewModel.basculerFavori(e.id, e.favori, viewModel::chargerEvenements));
        ((RecyclerView) findViewById(vue)).setAdapter(adapter);
        return adapter;
    }

    private void choisirBillets(boolean expires) {
        voirExpires = expires;
        findViewById(R.id.boutonAVenir).setAlpha(expires ? 0.5f : 1f);
        findViewById(R.id.boutonExpires).setAlpha(expires ? 1f : 0.5f);
        afficherBillets();
    }

    private void afficherBillets() {
        List<Reservation> liste = new ArrayList<>();
        List<Reservation> toutes = viewModel.getInscriptions().getValue();
        if (toutes != null) {
            for (Reservation r : toutes) {
                if (r.expire == voirExpires) {
                    liste.add(r);
                }
            }
        }
        billets.afficher(liste);
        afficherSi(R.id.blocBilletsVide, liste.isEmpty());
    }

    private void annuler(Reservation r) {
        Annulation.confirmer(this, r, () -> viewModel.annulerInscription(r.evenement.id, () -> {
            viewModel.chargerMesInscriptions();
            viewModel.chargerEvenements();
        }));
    }

    private void choisirVille() {
        startActivity(new Intent(this, VillesActivity.class));
    }

    private void configurerListes() {
        top = lier(R.id.listeTop, R.layout.item_evenement_top);
        tous = lier(R.id.listeTous, R.layout.item_evenement);
        resultats = lier(R.id.listeResultats, R.layout.item_evenement);
        favoris = lier(R.id.listeFavoris, R.layout.item_evenement);
        billets = new BilletAdapter(r -> ouvrirDetail(r.evenement), this::annuler);
        ((RecyclerView) findViewById(R.id.listeBillets)).setAdapter(billets);

        categoriesAccueil = new CategorieAdapter(
                R.layout.item_categorie_horizontale, this::choisirCategorie, null);
        categoriesRecherche = new CategorieAdapter(
                R.layout.item_categorie, this::choisirCategorie, null);
        ((RecyclerView) findViewById(R.id.listeCategoriesAccueil)).setAdapter(categoriesAccueil);
        ((RecyclerView) findViewById(R.id.grilleCategories)).setAdapter(categoriesRecherche);
    }



    private void afficherOnglet(int id) {
        afficherSi(R.id.ongletAccueil, id == R.id.onglet_accueil);
        afficherSi(R.id.ongletRecherche, id == R.id.onglet_recherche);
        afficherSi(R.id.ongletFavoris, id == R.id.onglet_favoris);
        afficherSi(R.id.ongletBillets, id == R.id.onglet_billets);
        afficherSi(R.id.ongletProfil, id == R.id.onglet_profil);
        afficherSi(R.id.boutonAjouter,
                id == R.id.onglet_accueil && new SessionManager(this).peutCreer());
    }

    private void afficherSi(int id, boolean visible) {
        findViewById(id).setVisibility(visible ? View.VISIBLE : View.GONE);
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
                rafraichir();
            }
        });
        findViewById(R.id.boutonDate).setOnClickListener(v -> choisirDate());
        MaterialButton tri = findViewById(R.id.boutonTri);
        tri.setOnClickListener(v -> {
            triPopularite = !triPopularite;
            tri.setText(triPopularite ? R.string.tri_popularite : R.string.tri_date);
            rafraichir();
        });
        findViewById(R.id.boutonEffacer).setOnClickListener(v -> {
            categorie = null;
            date = null;
            ((MaterialButton) findViewById(R.id.boutonDate)).setText(R.string.date);
            champRecherche.setText("");
            rafraichir();
        });
    }

    private void choisirDate() {
        LocalDate depart = date != null ? date : LocalDate.now();
        new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            date = LocalDate.of(annee, mois + 1, jour);
            ((MaterialButton) findViewById(R.id.boutonDate)).setText(date.toString());
            rafraichir();
        }, depart.getYear(), depart.getMonthValue() - 1, depart.getDayOfMonth()).show();
    }

    private void choisirCategorie(Categorie choisie) {
        categorie = choisie;
        navigation.setSelectedItemId(R.id.onglet_recherche);
        rafraichir();
    }

    private List<Evenement> evenements() {
        List<Evenement> liste = viewModel.getEvenements().getValue();
        return liste != null ? liste : new ArrayList<>();
    }

    // Recalcule l'accueil, la recherche et les favoris

    // fi rafraichir() : mel "String ville" 7atta "tous.afficher" (exclu)

    private void rafraichir() {
        String choix = preferences.getVille();
        ((TextView) findViewById(R.id.boutonVille)).setText(getString(R.string.format_ville,
                choix.isEmpty() ? getString(R.string.toutes_les_villes)
                        : Ville.valueOf(choix).libelle));
        List<Evenement> dansLaVille = new ArrayList<>();
        List<Evenement> mesFavoris = new ArrayList<>();
        for (Evenement e : evenements()) {
            if (choix.isEmpty() || (e.ville != null && choix.equals(e.ville.name()))) {
                dansLaVille.add(e);
            }
            if (e.favori) {
                mesFavoris.add(e);
            }
        }

        tous.afficher(dansLaVille);
        afficherSi(R.id.texteVide, dansLaVille.isEmpty());
        favoris.afficher(mesFavoris);
        afficherSi(R.id.texteFavorisVide, mesFavoris.isEmpty());

        // Top 5 : les événements à venir avec le plus d'inscrits
        String maintenant = java.time.LocalDateTime.now().toString();
        List<Evenement> populaires = new ArrayList<>();
        for (Evenement e : dansLaVille) {
            if (e.prochaine().compareTo(maintenant) > 0) {
                populaires.add(e);
            }
        }
        populaires.sort(parPopularite());
        top.afficher(populaires.subList(0, Math.min(5, populaires.size())));
        afficherSi(R.id.titreTop, !populaires.isEmpty());

        rafraichirRecherche(dansLaVille);
    }

    private Comparator<Evenement> parPopularite() {
        return Comparator.comparingLong((Evenement e) -> e.capacite - e.placesRestantes)
                .reversed();
    }

    private void rafraichirRecherche(List<Evenement> source) {
        String mot = texte(champRecherche).toLowerCase(Locale.FRANCE);
        boolean filtreActif = !mot.isEmpty() || categorie != null || date != null;
        List<Evenement> liste = new ArrayList<>();
        for (Evenement e : source) {
            if ((e.titre + " " + (e.ville == null ? "" : e.ville.libelle)).toLowerCase(Locale.FRANCE).contains(mot)
                    && (categorie == null || e.categorieId == categorie.id)
                    && (date == null || proposeLe(e, date.toString()))) {
                liste.add(e);
            }
        }
        if (triPopularite) {
            liste.sort(parPopularite());
        }
        resultats.afficher(filtreActif ? liste : new ArrayList<>());
        ((TextView) findViewById(R.id.texteFiltre)).setText(
                categorie != null ? categorie.type.toString() : getString(R.string.resultats));
        afficherSi(R.id.blocCategories, !filtreActif);
        afficherSi(R.id.blocResultats, filtreActif);
        afficherSi(R.id.texteResultatsVide, filtreActif && liste.isEmpty());
    }

    private boolean proposeLe(Evenement e, String jour) {
        for (Seance seance : e.seances) {
            if (seance.date.startsWith(jour)) {
                return true;
            }
        }
        return e.dateDebut.startsWith(jour);
    }

    private void configurerProfil() {
        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.texteNom)).setText(session.getNomComplet());
        ((TextView) findViewById(R.id.texteEmail)).setText(
                String.join("\n", session.getEmail(), session.getRole()));
        afficherSi(R.id.boutonGererCategories, session.estAdmin());
        afficherSi(R.id.boutonNouvelEvenement, session.peutCreer());
        afficherSi(R.id.boutonGererComptes, session.estSuperAdmin());
        findViewById(R.id.boutonGererComptes).setOnClickListener(
                v -> startActivity(new Intent(this, ComptesActivity.class)));
        findViewById(R.id.boutonGererCategories).setOnClickListener(
                v -> startActivity(new Intent(this, CategoriesActivity.class)));
        View.OnClickListener nouveau =
                v -> startActivity(new Intent(this, FormulaireEvenementActivity.class));
        findViewById(R.id.boutonNouvelEvenement).setOnClickListener(nouveau);
        findViewById(R.id.boutonAjouter).setOnClickListener(nouveau);
        findViewById(R.id.boutonDeconnexion).setOnClickListener(v -> {
            viewModel.viderCache();
            revenirALaConnexion();
        });
    }

    private void ouvrirDetail(Evenement evenement) {
        startActivity(new Intent(this, DetailEvenementActivity.class)
                .putExtra(Constantes.EXTRA_EVENEMENT_ID, evenement.id));
    }
}

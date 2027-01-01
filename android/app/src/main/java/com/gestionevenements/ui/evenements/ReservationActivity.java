package com.gestionevenements.ui.evenements;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.ReservationRequete;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.model.Seance;
import com.gestionevenements.model.Tarif;
import com.gestionevenements.ui.BaseActivity;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.Prix;
import com.gestionevenements.viewmodel.EvenementViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Choix de la date, de l'heure et des billets, puis acceptation des conditions. */
public class ReservationActivity extends BaseActivity {

    private static final DateTimeFormatter JOUR =
            DateTimeFormatter.ofPattern("EEE\nd MMM\nyyyy", Locale.FRANCE);
    private static final DateTimeFormatter HEURE =
            DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE);

    private EvenementViewModel viewModel;
    private Evenement evenement;
    private Seance choisie;
    // Séances à venir qui ont encore des places
    private final List<Seance> seances = new ArrayList<>();
    private final Map<String, Integer> quantites = new LinkedHashMap<>();
    private MaterialButton boutonReserver;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_reservation);
        MaterialToolbar barre = findViewById(R.id.barre);
        barre.setNavigationIcon(R.drawable.ic_retour);
        barre.setNavigationOnClickListener(v -> finish());
        boutonReserver = findViewById(R.id.boutonReserver);
        viewModel = new ViewModelProvider(this).get(EvenementViewModel.class);
        observerEtat(viewModel, findViewById(R.id.progression));
        viewModel.getEvenement().observe(this, this::afficher);
        viewModel.getTermine().observe(this, termine -> {
            if (termine) {
                finish();
            }
        });
        boutonReserver.setOnClickListener(v -> confirmer());
        viewModel.chargerDetail(getIntent().getLongExtra(Constantes.EXTRA_EVENEMENT_ID, 0));
    }

    private void afficher(Evenement e) {
        if (evenement != null) {
            return;
        }
        evenement = e;
        ((MaterialToolbar) findViewById(R.id.barre)).setTitle(e.titre);
        String maintenant = LocalDateTime.now().toString();
        for (Seance s : e.seances) {
            if (s.date.compareTo(maintenant) > 0 && s.placesRestantes > 0) {
                seances.add(s);
            }
        }
        if (e.tarifs.isEmpty()) {
            ajouterBillet("", "Entrée", 0, 1);
        }
        for (Tarif t : e.tarifs) {
            ajouterBillet(t.libelle, t.libelle, prix(t), 0);
        }
        if (seances.isEmpty()) {
            ((TextView) findViewById(R.id.textePlacesRestantes)).setText(R.string.indisponible);
        } else {
            choisir(seances.get(0));
        }
    }

    // Redessine les cartes de dates et les heures de la date choisie
    private void choisir(Seance seance) {
        choisie = seance;
        // Moins de places sur cette séance : on remet les compteurs à zéro
        if (total() > maximum()) {
            quantites.replaceAll((cle, q) -> 0);
        }
        LinearLayout dates = findViewById(R.id.listeDates);
        LinearLayout heures = findViewById(R.id.listeHeures);
        dates.removeAllViews();
        heures.removeAllViews();
        String jourChoisi = jour(seance);
        String dernierJour = "";
        for (Seance s : seances) {
            LocalDateTime date = LocalDateTime.parse(s.date);
            if (!jour(s).equals(dernierJour)) {
                dernierJour = jour(s);
                dates.addView(carte(date.format(JOUR), jour(s).equals(jourChoisi), s));
            }
            if (jour(s).equals(jourChoisi)) {
                heures.addView(carte(date.format(HEURE), s == seance, s));
            }
        }
        ((TextView) findViewById(R.id.textePlacesRestantes))
                .setText(seance.placesRestantes + " places restantes");
        actualiser();
    }

    private String jour(Seance s) {
        return s.date.substring(0, 10);
    }

    private TextView carte(String texte, boolean active, Seance seance) {
        TextView carte = new TextView(this);
        carte.setText(texte);
        carte.setGravity(Gravity.CENTER);
        carte.setTextSize(16);
        carte.setTextColor(active ? 0xFF0079CA : 0xFF0E1F29);
        carte.setBackgroundResource(active ? R.drawable.fond_choix_actif : R.drawable.fond_choix);
        carte.setMinWidth(dp(96));
        carte.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams taille = new LinearLayout.LayoutParams(-2, -2);
        taille.setMarginEnd(dp(12));
        carte.setLayoutParams(taille);
        carte.setOnClickListener(v -> choisir(seance));
        return carte;
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }

    private double prix(Tarif t) {
        return t.prix * (100 - (evenement.remise == null ? 0 : evenement.remise)) / 100;
    }

    private void ajouterBillet(String cle, String nom, double prix, int depart) {
        quantites.put(cle, depart);
        LinearLayout liste = findViewById(R.id.listeTarifs);
        View billet = getLayoutInflater().inflate(R.layout.item_ticket, liste, false);
        ((TextView) billet.findViewById(R.id.texteNomBillet)).setText(nom);
        ((TextView) billet.findViewById(R.id.textePrixBillet)).setText(Prix.format(prix));
        billet.setTag(cle);
        billet.findViewById(R.id.boutonMoins).setOnClickListener(v -> changer(cle, -1));
        billet.findViewById(R.id.boutonPlus).setOnClickListener(v -> changer(cle, 1));
        liste.addView(billet);
    }

    // Ni plus que le maximum par réservation, ni plus que les places restantes
    private int maximum() {
        int max = (int) choisie.placesRestantes;
        return evenement.maxParCommande == null ? max : Math.min(max, evenement.maxParCommande);
    }

    private void changer(String cle, int pas) {
        int nouveau = quantites.get(cle) + pas;
        if (choisie == null || nouveau < 0 || (pas > 0 && total() >= maximum())) {
            return;
        }
        quantites.put(cle, nouveau);
        actualiser();
    }

    private void actualiser() {
        LinearLayout liste = findViewById(R.id.listeTarifs);
        for (int i = 0; i < liste.getChildCount(); i++) {
            View billet = liste.getChildAt(i);
            int quantite = quantites.get((String) billet.getTag());
            ((TextView) billet.findViewById(R.id.texteQuantite))
                    .setText(String.valueOf(quantite));
            billet.findViewById(R.id.boutonMoins).setEnabled(quantite > 0);
            billet.findViewById(R.id.boutonPlus).setEnabled(total() < maximum());
        }
        boutonReserver.setText("Réserver — " + Prix.format(montant()));
        boutonReserver.setEnabled(total() > 0);
    }

    private int total() {
        int total = 0;
        for (int q : quantites.values()) {
            total += q;
        }
        return total;
    }

    private double montant() {
        double montant = 0;
        for (Tarif t : evenement.tarifs) {
            montant += prix(t) * quantites.get(t.libelle);
        }
        return montant;
    }

    private void confirmer() {
        Seance seance = choisie;
        StringBuilder recap = new StringBuilder(FormatDate.lisible(seance.date)).append('\n');
        for (Map.Entry<String, Integer> q : quantites.entrySet()) {
            if (q.getValue() > 0) {
                recap.append(q.getValue()).append(" x ")
                        .append(q.getKey().isEmpty() ? "Entrée" : q.getKey()).append('\n');
            }
        }
        recap.append("Total : ").append(Prix.format(montant()))
                .append(" (paiement sur place)\n\n")
                .append(getString(R.string.conditions));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.avant_de_reserver)
                .setMessage(recap)
                .setPositiveButton(R.string.accepter_reserver, (d, i) -> envoyer(seance))
                .setNegativeButton(R.string.retour, null)
                .show();
    }

    private void envoyer(Seance seance) {
        ReservationRequete requete = new ReservationRequete();
        requete.date = seance.date;
        if (evenement.tarifs.isEmpty()) {
            requete.nbPersonnes = quantites.get("");
        } else {
            requete.quantites = quantites;
        }
        viewModel.reserver(evenement.id, requete);
    }
}

package com.gestionevenements.ui.evenements;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Choix de la date et du nombre de personnes, puis acceptation des conditions. */
public class ReservationActivity extends BaseActivity {

    private EvenementViewModel viewModel;
    private Evenement evenement;
    private final Map<String, Integer> quantites = new LinkedHashMap<>();
    private final List<Seance> seances = new ArrayList<>();
    private RadioGroup dates;
    private MaterialButton boutonReserver;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_reservation);
        activerRetour(findViewById(R.id.barre));
        dates = findViewById(R.id.groupeDates);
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
        ((TextView) findViewById(R.id.texteTitre)).setText(e.titre);
        String maintenant = java.time.LocalDateTime.now().toString();
        for (Seance s : e.seances) {
            if (s.date.compareTo(maintenant) <= 0 || s.placesRestantes <= 0) {
                continue;
            }
            RadioButton choix = new RadioButton(this);
            choix.setId(View.generateViewId());
            choix.setText(FormatDate.lisible(s.date) + " · " + s.placesRestantes + " places");
            seances.add(s);
            dates.addView(choix);
        }
        if (!seances.isEmpty()) {
            dates.check(dates.getChildAt(0).getId());
        }
        LinearLayout billets = findViewById(R.id.listeTarifs);
        if (e.tarifs.isEmpty()) {
            billets.addView(ligne("", "Personnes (gratuit)", 1));
        }
        for (Tarif t : e.tarifs) {
            billets.addView(ligne(t.libelle, t.libelle + "\n" + Prix.format(prix(t)), 0));
        }
        calculer();
    }

    private double prix(Tarif t) {
        return t.prix * (100 - (evenement.remise == null ? 0 : evenement.remise)) / 100;
    }

    // Une ligne : libellé, bouton -, quantité, bouton +
    private View ligne(String cle, String libelle, int depart) {
        quantites.put(cle, depart);
        LinearLayout ligne = new LinearLayout(this);
        ligne.setGravity(Gravity.CENTER_VERTICAL);
        ligne.setPadding(0, 16, 0, 16);
        TextView nom = new TextView(this);
        nom.setText(libelle);
        nom.setTextSize(16);
        TextView nombre = new TextView(this);
        nombre.setText(String.valueOf(depart));
        nombre.setGravity(Gravity.CENTER);
        nombre.setMinWidth(96);
        Button moins = new MaterialButton(this);
        moins.setText("−");
        Button plus = new MaterialButton(this);
        plus.setText("+");
        moins.setOnClickListener(v -> changer(cle, -1, nombre));
        plus.setOnClickListener(v -> changer(cle, 1, nombre));
        ligne.addView(nom, new LinearLayout.LayoutParams(0, -2, 1));
        ligne.addView(moins, new LinearLayout.LayoutParams(130, -2));
        ligne.addView(nombre);
        ligne.addView(plus, new LinearLayout.LayoutParams(130, -2));
        return ligne;
    }

    private void changer(String cle, int pas, TextView nombre) {
        int nouveau = quantites.get(cle) + pas;
        int max = evenement.maxParCommande == null ? evenement.capacite : evenement.maxParCommande;
        if (nouveau < 0 || (pas > 0 && total() >= max)) {
            return;
        }
        quantites.put(cle, nouveau);
        nombre.setText(String.valueOf(nouveau));
        calculer();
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

    private void calculer() {
        boutonReserver.setText("Réserver — " + Prix.format(montant()));
        boutonReserver.setEnabled(total() > 0 && !seances.isEmpty());
    }

    private void confirmer() {
        Seance seance = seances.get(
                dates.indexOfChild(dates.findViewById(dates.getCheckedRadioButtonId())));
        StringBuilder recap = new StringBuilder(FormatDate.lisible(seance.date)).append('\n');
        for (Map.Entry<String, Integer> q : quantites.entrySet()) {
            if (q.getValue() > 0) {
                recap.append(q.getValue()).append(" x ")
                        .append(q.getKey().isEmpty() ? "personne" : q.getKey()).append('\n');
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

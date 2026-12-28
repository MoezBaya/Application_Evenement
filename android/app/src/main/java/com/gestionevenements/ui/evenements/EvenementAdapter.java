package com.gestionevenements.ui.evenements;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.Images;
import com.gestionevenements.util.Preferences;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Cartes d'événements : grandes cartes, ou affiches numérotées pour le Top 5. */
public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    private final List<Evenement> evenements = new ArrayList<>();
    private final int disposition;
    private final Consumer<Evenement> auClic;
    private final Consumer<Evenement> auClicAnnuler;
    private final Runnable apresFavori;

    public EvenementAdapter(int disposition, Consumer<Evenement> auClic,
                            Consumer<Evenement> auClicAnnuler, Runnable apresFavori) {
        this.disposition = disposition;
        this.auClic = auClic;
        this.auClicAnnuler = auClicAnnuler;
        this.apresFavori = apresFavori;
    }

    public void afficher(List<Evenement> liste) {
        evenements.clear();
        evenements.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Vue(LayoutInflater.from(parent.getContext())
                .inflate(disposition, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Evenement evenement = evenements.get(position);
        Preferences preferences = new Preferences(vue.itemView.getContext());
        vue.titre.setText(evenement.titre);
        Images.charger(vue.image, evenement.imageUrl);
        vue.itemView.setOnClickListener(v -> auClic.accept(evenement));
        vue.favori.setImageResource(preferences.estFavori(evenement.id)
                ? R.drawable.ic_coeur_plein : R.drawable.ic_coeur);
        vue.favori.setOnClickListener(v -> {
            preferences.basculerFavori(evenement.id);
            apresFavori.run();
        });
        if (vue.rang != null) {
            vue.rang.setText(String.valueOf(position + 1));
        }
        if (vue.lieu != null) {
            vue.lieu.setText(evenement.lieu);
            vue.date.setText(FormatDate.lisible(evenement.dateDebut));
            afficherBadge(vue.badge, evenement);
            vue.annuler.setVisibility(auClicAnnuler == null ? View.GONE : View.VISIBLE);
            if (auClicAnnuler != null) {
                vue.annuler.setOnClickListener(v -> auClicAnnuler.accept(evenement));
            }
        }
    }

    private void afficherBadge(TextView badge, Evenement e) {
        boolean complet = e.capacite > 0 && e.placesRestantes <= 0;
        boolean presqueComplet = e.capacite > 0 && e.placesRestantes <= e.capacite / 5;
        badge.setVisibility(complet || presqueComplet ? View.VISIBLE : View.GONE);
        badge.setText(complet ? R.string.complet : R.string.dernieres_places);
    }

    @Override
    public int getItemCount() {
        return evenements.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView titre;
        final TextView lieu;
        final TextView date;
        final TextView badge;
        final TextView rang;
        final ImageButton favori;
        final View annuler;

        Vue(View vue) {
            super(vue);
            image = vue.findViewById(R.id.image);
            titre = vue.findViewById(R.id.texteTitre);
            lieu = vue.findViewById(R.id.texteLieu);
            date = vue.findViewById(R.id.texteDate);
            badge = vue.findViewById(R.id.texteBadge);
            rang = vue.findViewById(R.id.texteRang);
            favori = vue.findViewById(R.id.boutonFavori);
            annuler = vue.findViewById(R.id.boutonAnnuler);
        }
    }
}

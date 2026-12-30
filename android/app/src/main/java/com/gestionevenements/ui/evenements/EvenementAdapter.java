package com.gestionevenements.ui.evenements;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Cartes d'événements : grandes cartes, ou affiches numérotées pour le Top 5. */
public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    private final List<Evenement> evenements = new ArrayList<>();
    private final int disposition;
    private final Consumer<Evenement> auClic;

    private final Consumer<Evenement> auClicInscription;
    private final Consumer<Evenement> auClicFavori;

    public EvenementAdapter(int disposition, Consumer<Evenement> auClic,
                            Consumer<Evenement> auClicInscription,
                            Consumer<Evenement> auClicFavori) {
        this.disposition = disposition;
        this.auClic = auClic;
        this.auClicInscription = auClicInscription;
        this.auClicFavori = auClicFavori;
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
        Evenement e = evenements.get(position);
        vue.titre.setText(e.titre);
        Images.charger(vue.image, e.imageUrl);
        vue.itemView.setOnClickListener(v -> auClic.accept(e));
        vue.favori.setImageResource(e.favori ? R.drawable.ic_coeur_plein : R.drawable.ic_coeur);
        vue.favori.setOnClickListener(v -> auClicFavori.accept(e));
        if (vue.rang != null) {
            vue.rang.setText(String.valueOf(position + 1));
        }
        if (vue.lieu != null) {
            vue.lieu.setText(e.ville == null ? e.lieu : e.lieu + " · " + e.ville.libelle);
            vue.date.setText(FormatDate.lisible(e.dateDebut));
            afficherBadge(vue.badge, e);
            afficherInscription(vue, e);
        }
    }

    private void afficherInscription(Vue vue, Evenement e) {
        vue.places.setText(vue.itemView.getContext().getString(
                R.string.format_places, e.placesRestantes, e.capacite));
        boolean commence = e.dateDebut.compareTo(LocalDateTime.now().toString()) <= 0;
        boolean complet = e.placesRestantes <= 0;
        vue.inscription.setText(e.inscrit ? R.string.annuler_inscription
                : complet ? R.string.complet : R.string.sinscrire);
        vue.inscription.setEnabled(e.inscrit || (!complet && !commence));
        vue.inscription.setOnClickListener(v -> auClicInscription.accept(e));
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
        final TextView places;
        final Button inscription;


        Vue(View vue) {
            super(vue);
            image = vue.findViewById(R.id.image);
            titre = vue.findViewById(R.id.texteTitre);
            lieu = vue.findViewById(R.id.texteLieu);
            date = vue.findViewById(R.id.texteDate);
            badge = vue.findViewById(R.id.texteBadge);
            rang = vue.findViewById(R.id.texteRang);
            favori = vue.findViewById(R.id.boutonFavori);
            places = vue.findViewById(R.id.textePlaces);
            inscription = vue.findViewById(R.id.boutonInscription);
        }
    }
}

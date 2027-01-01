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
import com.gestionevenements.util.Prix;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Cartes d'événements. La réservation se fait depuis l'écran de détail. */
public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    private final List<Evenement> evenements = new ArrayList<>();
    private final int disposition;
    private final Consumer<Evenement> auClic;
    private final Consumer<Evenement> auClicFavori;
    private final Consumer<Evenement> auClicAnnuler;

    public EvenementAdapter(int disposition, Consumer<Evenement> auClic,
                            Consumer<Evenement> auClicFavori, Consumer<Evenement> auClicAnnuler) {
        this.disposition = disposition;
        this.auClic = auClic;
        this.auClicFavori = auClicFavori;
        this.auClicAnnuler = auClicAnnuler;
    }

    public EvenementAdapter(int disposition, Consumer<Evenement> auClic,
                            Consumer<Evenement> auClicFavori) {
        this(disposition, auClic, auClicFavori, null);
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
            vue.lieu.setText(e.ville == null ? e.lieu : e.ville.libelle);
            vue.date.setText(FormatDate.lisible(e.prochaine()));
            String note = e.nbAvis == 0 ? ""
                    : String.format(Locale.FRANCE, "★ %.1f (%d)  ·  ", e.noteMoyenne, e.nbAvis);
            vue.places.setText(note + Prix.format(e.prixMinimum()));
            afficherBadge(vue.badge, e);
        }
        if (vue.annuler != null) {
            vue.annuler.setVisibility(auClicAnnuler != null ? View.VISIBLE : View.GONE);
            if (auClicAnnuler != null) {
                vue.annuler.setOnClickListener(v -> auClicAnnuler.accept(e));
            }
        }
    }

    private void afficherBadge(TextView badge, Evenement e) {
        List<String> textes = new ArrayList<>();
        if (e.nouveau) {
            textes.add("NOUVEAU");
        }
        if (e.remise != null && e.remise > 0) {
            textes.add("PROMO -" + e.remise + "%");
        }
        if (e.capacite > 0 && e.placesRestantes <= 0) {
            textes.add("COMPLET");
        } else if (e.capacite > 0 && e.placesRestantes <= e.capacite / 5) {
            textes.add("DERNIÈRES PLACES");
        }
        badge.setVisibility(textes.isEmpty() ? View.GONE : View.VISIBLE);
        badge.setText(String.join("  ·  ", textes));
    }

    @Override
    public int getItemCount() {
        return evenements.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView titre, lieu, date, badge, rang, places;
        final ImageButton favori;
        final ImageButton annuler;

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
            annuler = vue.findViewById(R.id.boutonAnnuler);
        }
    }
}

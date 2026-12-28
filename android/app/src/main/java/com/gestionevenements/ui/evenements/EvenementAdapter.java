package com.gestionevenements.ui.evenements;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.gestionevenements.R;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.util.FormatDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    private final List<Evenement> evenements = new ArrayList<>();
    private final Consumer<Evenement> auClic;
    private final Consumer<Evenement> auClicAnnuler;

    public EvenementAdapter(Consumer<Evenement> auClic, Consumer<Evenement> auClicAnnuler) {
        this.auClic = auClic;
        this.auClicAnnuler = auClicAnnuler;
    }

    public void afficher(List<Evenement> liste) {
        evenements.clear();
        evenements.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_evenement, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Evenement evenement = evenements.get(position);
        vue.titre.setText(evenement.titre);
        vue.lieu.setText(evenement.lieu);
        vue.date.setText(FormatDate.lisible(evenement.dateDebut));
        Glide.with(vue.image)
                .load(evenement.imageUrl)
                .placeholder(R.drawable.ic_evenement)
                .error(R.drawable.ic_evenement)
                .into(vue.image);
        vue.itemView.setOnClickListener(v -> auClic.accept(evenement));
        vue.annuler.setVisibility(auClicAnnuler == null ? View.GONE : View.VISIBLE);
        if (auClicAnnuler != null) {
            vue.annuler.setOnClickListener(v -> auClicAnnuler.accept(evenement));
        }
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
        final View annuler;

        Vue(View vue) {
            super(vue);
            image = vue.findViewById(R.id.image);
            titre = vue.findViewById(R.id.texteTitre);
            lieu = vue.findViewById(R.id.texteLieu);
            date = vue.findViewById(R.id.texteDate);
            annuler = vue.findViewById(R.id.boutonAnnuler);
        }
    }
}

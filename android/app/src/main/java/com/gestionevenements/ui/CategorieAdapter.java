package com.gestionevenements.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.model.Categorie;
import com.gestionevenements.util.Images;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CategorieAdapter extends RecyclerView.Adapter<CategorieAdapter.Vue> {

    private final List<Categorie> categories = new ArrayList<>();
    private final int disposition;
    private final Consumer<Categorie> auClic;
    private final Consumer<Categorie> auClicSupprimer;

    public CategorieAdapter(int disposition,
                            Consumer<Categorie> auClic,
                            Consumer<Categorie> auClicSupprimer) {
        this.disposition = disposition;
        this.auClic = auClic;
        this.auClicSupprimer = auClicSupprimer;
    }

    public void afficher(List<Categorie> liste) {
        categories.clear();
        categories.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(disposition, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Categorie categorie = categories.get(position);

        vue.type.setText(
                categorie.type != null
                        ? categorie.type.toString()
                        : "AUTRE"
        );

        Images.charger(vue.image, categorie.imageUrl);

        vue.itemView.setOnClickListener(v -> {
            if (auClic != null) {
                auClic.accept(categorie);
            }
        });

        if (vue.supprimer != null) {
            vue.supprimer.setVisibility(
                    auClicSupprimer == null ? View.GONE : View.VISIBLE
            );

            if (auClicSupprimer != null) {
                vue.supprimer.setOnClickListener(
                        v -> auClicSupprimer.accept(categorie)
                );
            }
        }
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView type;
        final View supprimer;

        Vue(View vue) {
            super(vue);
            image = vue.findViewById(R.id.imageCategorie);
            type = vue.findViewById(R.id.texteNomCategorie);   // ← CORRIGÉ
            supprimer = vue.findViewById(R.id.boutonSupprimerCategorie);
        }
    }
}


package com.gestionevenements.ui.evenements;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gestionevenements.R;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.util.FormatDate;
import com.gestionevenements.util.Images;
import com.gestionevenements.util.Prix;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BilletAdapter extends RecyclerView.Adapter<BilletAdapter.Vue> {

    private final List<Reservation> billets = new ArrayList<>();
    private final Consumer<Reservation> auClic;
    private final Consumer<Reservation> auClicAnnuler;

    public BilletAdapter(Consumer<Reservation> auClic, Consumer<Reservation> auClicAnnuler) {
        this.auClic = auClic;
        this.auClicAnnuler = auClicAnnuler;
    }

    public void afficher(List<Reservation> liste) {
        billets.clear();
        billets.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Vue(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_billet, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Reservation r = billets.get(position);
        Images.charger(vue.image, r.evenement.imageUrl);
        vue.titre.setText(r.evenement.titre);
        boolean annule = "ANNULEE".equals(r.statut);
        String texte = FormatDate.lisible(r.date) + "\n" + r.detail + "\nTotal : "
                + Prix.format(r.montant);
        if (annule) {
            texte += "\nAnnulé" + (r.montantRembourse != null && r.montantRembourse > 0
                    ? " · remboursement : " + Prix.format(r.montantRembourse) : "");
        }
        vue.texte.setText(texte);
        vue.itemView.setOnClickListener(v -> auClic.accept(r));
        vue.annuler.setVisibility(r.expire ? View.GONE : View.VISIBLE);
        vue.annuler.setOnClickListener(v -> auClicAnnuler.accept(r));
    }

    @Override
    public int getItemCount() {
        return billets.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView titre, texte;
        final View annuler;

        Vue(View vue) {
            super(vue);
            image = vue.findViewById(R.id.imageBillet);
            titre = vue.findViewById(R.id.texteTitreBillet);
            texte = vue.findViewById(R.id.texteBillet);
            annuler = vue.findViewById(R.id.boutonAnnulerBillet);
        }
    }
}

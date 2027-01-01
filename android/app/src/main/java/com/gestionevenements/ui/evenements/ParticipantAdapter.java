package com.gestionevenements.ui.evenements;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.gestionevenements.R;
import com.gestionevenements.model.Inscription;
import java.util.ArrayList;
import java.util.List;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.Vue> {

    private final List<Inscription> participants = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void afficher(List<Inscription> liste) {
        participants.clear();
        participants.addAll(liste);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Vue(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Inscription p = participants.get(position);
        vue.texte.setText(vue.itemView.getContext()
                .getString(R.string.format_participant, p.nomComplet, p.email, p.statut)
                + "\n" + com.gestionevenements.util.FormatDate.lisible(p.dateSeance)
                + "\n" + (p.detail == null ? "" : p.detail)
                + " · " + com.gestionevenements.util.Prix.format(p.montant));
    }

    @Override
    public int getItemCount() {
        return participants.size();
    }

    /** Références vers les éléments d'une carte. */
    static class Vue extends RecyclerView.ViewHolder {
        final TextView texte;

        Vue(View vue) {
            super(vue);
            texte = vue.findViewById(R.id.texteParticipant);
        }
    }
}

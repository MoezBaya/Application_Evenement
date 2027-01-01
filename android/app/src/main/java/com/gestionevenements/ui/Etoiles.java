package com.gestionevenements.ui;

import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

/** Étoiles dorées : affichage d'une note et choix par toucher. */
public final class Etoiles {

    public static final int OR = 0xFFFFB400;

    private Etoiles() {
    }

    public static String texte(double note) {
        int pleines = (int) Math.max(0, Math.min(5, Math.round(note)));
        return "★★★★★".substring(0, pleines) + "☆☆☆☆☆".substring(pleines);
    }

    // Remplit la ligne avec 5 étoiles cliquables
    public static void choisir(LinearLayout ligne, int depart, IntConsumer auChoix) {
        ligne.removeAllViews();
        for (int i = 1; i <= 5; i++) {
            int note = i;
            TextView etoile = new TextView(ligne.getContext());
            etoile.setText(i <= depart ? "★" : "☆");
            etoile.setTextSize(40);
            etoile.setTextColor(OR);
            etoile.setPadding(8, 0, 8, 0);
            etoile.setOnClickListener(v -> {
                auChoix.accept(note);
                choisir(ligne, note, auChoix);
            });
            ligne.addView(etoile);
        }
    }
}

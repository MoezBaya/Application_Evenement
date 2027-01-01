package com.gestionevenements.ui;

import android.content.Context;

import com.gestionevenements.R;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.util.Prix;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Confirmation d'annulation avec le montant remboursé. */
public final class Annulation {

    private Annulation() {
    }

    public static void confirmer(Context contexte, Reservation r, Runnable annuler) {
        MaterialAlertDialogBuilder dialogue = new MaterialAlertDialogBuilder(contexte)
                .setTitle(R.string.annuler_inscription);
        if (r.pourcentRemboursement < 0) {
            dialogue.setMessage(R.string.annulation_impossible)
                    .setPositiveButton(android.R.string.ok, null);
        } else {
            String message = r.montant == 0 ? "Confirmer l'annulation ?"
                    : "Vous serez remboursé à " + r.pourcentRemboursement + " % : "
                    + Prix.format(r.montant * r.pourcentRemboursement / 100);
            dialogue.setMessage(message)
                    .setPositiveButton(R.string.confirmer, (d, i) -> annuler.run())
                    .setNegativeButton(R.string.retour, null);
        }
        dialogue.show();
    }
}

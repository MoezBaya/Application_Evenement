package com.gestionevenements.util;

import java.text.DecimalFormat;

public final class Prix {

    private Prix() {
    }

    public static String format(double montant) {
        return montant == 0 ? "Gratuit" : new DecimalFormat("0.###").format(montant) + " DT";
    }
}

package com.gestionevenements.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class FormatDate {

    private static final DateTimeFormatter AFFICHAGE =
            DateTimeFormatter.ofPattern("d MMM yyyy 'à' HH:mm", Locale.FRANCE);

    private FormatDate() {}

    public static String lisible(LocalDateTime date) {
        return date.format(AFFICHAGE);
    }

    // Texte reçu du serveur, ex. 2027-03-10T09:00:00
    public static String lisible(String dateIso) {
        try {
            return lisible(LocalDateTime.parse(dateIso));
        } catch (DateTimeParseException | NullPointerException e) {
            return "";
        }
    }
}

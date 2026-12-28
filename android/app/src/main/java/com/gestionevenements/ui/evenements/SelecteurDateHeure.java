package com.gestionevenements.ui.evenements;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import java.time.LocalDateTime;
import java.util.function.Consumer;

final class SelecteurDateHeure {

    private SelecteurDateHeure() {
    }

    static void choisir(Context contexte, LocalDateTime initiale, Consumer<LocalDateTime> resultat) {
        LocalDateTime depart = initiale != null
                ? initiale
                : LocalDateTime.now().plusDays(1);

        new DatePickerDialog(contexte, (
                vueDate, annee, mois, jour) ->
                new TimePickerDialog(contexte, (
                        vueHeure, heure, minute) ->
                        resultat.accept(LocalDateTime.of(annee, mois + 1, jour, heure, minute)),
                        depart.getHour(), depart.getMinute(), true).show(),
                depart.getYear(), depart.getMonthValue() - 1, depart.getDayOfMonth()).show();
    }
}

package com.gestionevenements.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Les dates des événements sont en heure de Tunis, pas celle du serveur (UTC). */
public final class Horloge {

    private Horloge() {
    }

    public static LocalDateTime maintenant() {
        return LocalDateTime.now(ZoneId.of("Africa/Tunis"));
    }
}

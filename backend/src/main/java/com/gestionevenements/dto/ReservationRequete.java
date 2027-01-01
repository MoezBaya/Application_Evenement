package com.gestionevenements.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** quantites : nombre de billets par catégorie. nbPersonnes : événement gratuit. */
public record ReservationRequete(
        LocalDateTime date, Map<String, Integer> quantites, Integer nbPersonnes) {
}

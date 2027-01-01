package com.gestionevenements.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationReponse(
        EvenementReponse evenement,
        LocalDateTime date,
        int nbPersonnes,
        String detail,
        BigDecimal montant,
        String statut,
        BigDecimal montantRembourse,
        int pourcentRemboursement,
        boolean expire) {
}

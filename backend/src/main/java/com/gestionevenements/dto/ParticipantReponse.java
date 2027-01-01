package com.gestionevenements.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParticipantReponse(
        String nomComplet, String email, String statut, LocalDateTime dateInscription,
        int nbPersonnes, String detail, LocalDateTime dateSeance, BigDecimal montant) {
}

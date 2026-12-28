package com.gestionevenements.dto;

import java.time.LocalDateTime;

public record ParticipantReponse(
        String nomComplet, String email, String statut, LocalDateTime dateInscription) {
}

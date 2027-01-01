package com.gestionevenements.dto;

import java.time.LocalDateTime;

public record AvisReponse(
        Long id, Long utilisateurId, String auteur, int note, String commentaire,
        LocalDateTime date) {
}

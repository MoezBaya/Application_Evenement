package com.gestionevenements.dto;

public record ConnexionReponse(
        String token, Long utilisateurId, String nomComplet, String email, String role) {
}

package com.gestionevenements.dto;

import java.time.LocalDateTime;

public record EvenementReponse(
        Long id,
        String titre,
        String description,
        String lieu,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        int capacite,
        long placesRestantes,
        Long categorieId,
        String categorieNom,
        Long organisateurId,
        String organisateurNom,
        String imageUrl,
        boolean inscrit) { }

package com.gestionevenements.dto;

import java.util.List;
import com.gestionevenements.entity.Ville;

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
        boolean inscrit,
        Ville ville ,
        boolean favori,
        List<TarifDto> tarifs,
        List<SeanceReponse> seances,
        LocalDateTime prochaineDate,
        Integer maxParCommande,
        Integer remise,
        List<String> imageUrls,
        double noteMoyenne,
        long nbAvis,
        boolean nouveau) { }

package com.gestionevenements.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EvenementRequete(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre est trop long")
        String titre,

        @NotBlank(message = "La description est obligatoire")
        @Size(max = 2000, message = "La description est trop longue")
        String description,

        @NotBlank(message = "Le lieu est obligatoire")
        @Size(max = 200, message = "Le lieu est trop long")
        String lieu,

        @NotNull(message = "La date de début est obligatoire")
        LocalDateTime dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDateTime dateFin,

        @NotNull(message = "La capacité est obligatoire")
        @Min(value = 1, message = "La capacité doit être d'au moins 1")
        Integer capacite,

        @NotNull(message = "La catégorie est obligatoire")
        Long categorieId,

        @Size(max = 500, message = "L'adresse de l'image est trop longue")
        String imageUrl ) { }

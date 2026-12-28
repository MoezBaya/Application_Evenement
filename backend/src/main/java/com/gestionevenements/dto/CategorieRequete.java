package com.gestionevenements.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategorieRequete(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50, message = "Le nom est trop long")
        String nom,

        @Size(max = 500, message = "L'adresse de l'image est trop longue")
        String imageUrl) {
}

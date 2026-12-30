package com.gestionevenements.dto;

import com.gestionevenements.entity.TypeCategorie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategorieRequete(

        @Size(max = 500, message = "L'adresse de l'image est trop longue")
        String imageUrl ,
        @NotNull(message = "Le type est obligatoire")
        TypeCategorie type) {
}

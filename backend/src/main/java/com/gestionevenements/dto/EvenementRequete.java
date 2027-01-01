package com.gestionevenements.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import java.util.List;
import com.gestionevenements.entity.Ville;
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


        @NotNull(message = "La ville est obligatoire")
        Ville ville ,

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
        String imageUrl,

        @Size(max = 6, message = "6 photos maximum")
        List<@Size(max = 500) String> imageUrls,

        @Size(max = 10, message = "10 catégories de billets maximum")
        List<@Valid TarifDto> tarifs,

        @Size(max = 30, message = "30 dates maximum")
        List<@NotNull LocalDateTime> autresDates,

        @Min(value = 1, message = "Le maximum par commande doit être d'au moins 1")
        Integer maxParCommande,

        @Min(value = 0, message = "La remise doit être entre 0 et 90")
        @Max(value = 90, message = "La remise doit être entre 0 et 90")
        Integer remise) { }

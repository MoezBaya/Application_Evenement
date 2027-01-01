package com.gestionevenements.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TarifDto(
        @NotBlank(message = "Le nom de la catégorie de billet est obligatoire")
        @Size(max = 60, message = "Nom de catégorie trop long")
        String libelle,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0", message = "Le prix ne peut pas être négatif")
        @Digits(integer = 6, fraction = 3, message = "Prix non valide")
        BigDecimal prix) {
}

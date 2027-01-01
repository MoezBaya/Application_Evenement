package com.gestionevenements.dto;

import jakarta.validation.constraints.*;

public record AvisRequete(
        @NotNull @Min(1) @Max(5) Integer note,
        @Size(max = 500, message = "Commentaire trop long") String commentaire) {
}

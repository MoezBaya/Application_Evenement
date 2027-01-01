package com.gestionevenements.dto;

import java.time.LocalDateTime;

public record SeanceReponse(LocalDateTime date, long placesRestantes) {
}

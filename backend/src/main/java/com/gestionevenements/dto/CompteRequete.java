package com.gestionevenements.dto;

import com.gestionevenements.entity.Role;
import jakarta.validation.constraints.NotNull;

public record CompteRequete(@NotNull Role role, boolean bloque) {
}

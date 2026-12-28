package com.gestionevenements.dto;

import java.util.Map;

public record ErreurReponse(int statut, String message, Map<String, String> details) {
}

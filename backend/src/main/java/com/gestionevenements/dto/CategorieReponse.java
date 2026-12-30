package com.gestionevenements.dto;

import com.gestionevenements.entity.TypeCategorie;

public record CategorieReponse(Long id, String imageUrl , TypeCategorie type) {
}

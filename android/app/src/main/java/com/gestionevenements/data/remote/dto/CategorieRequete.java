package com.gestionevenements.data.remote.dto;

/** Catégorie à créer ou modifier. */
public class CategorieRequete {
    public String nom;
    public String imageUrl;

    public CategorieRequete(String nom, String imageUrl) {
        this.nom = nom;
        this.imageUrl = imageUrl;
    }
}

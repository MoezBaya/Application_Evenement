package com.gestionevenements.model;

/** Catégorie d'événement. */
public class Categorie {
    public long id;
    public String nom;

    // Texte affiché dans la liste déroulante
    @Override
    public String toString() {
        return nom;
    }
}

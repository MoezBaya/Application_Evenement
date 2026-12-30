package com.gestionevenements.model;


public class Categorie {

    public long id;
    public String imageUrl;
    public TypeCategorie type;

    @Override
    public String toString() {
        return type == null ? "":  type.libelle ;
    }
}

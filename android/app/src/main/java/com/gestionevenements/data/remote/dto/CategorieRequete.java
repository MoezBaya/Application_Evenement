package com.gestionevenements.data.remote.dto;

import com.gestionevenements.model.TypeCategorie;

public class CategorieRequete {

    public String imageUrl;
    public TypeCategorie type;

    public CategorieRequete( String imageUrl, TypeCategorie type) {
        this.imageUrl = imageUrl;
        this.type = type;
    }

    public CategorieRequete() {

    }
}

package com.gestionevenements.model;

public enum TypeCategorie {
    CONCERT("Concert"),
    CONFERENCE("Conférence"),
    ATELIER("Atelier"),
    SPORT("Sport"),
    CULTURE("Culture"),
    CINEMA("Cinéma"),
    THEATRE("Théâtre"),
    FESTIVAL("Festival"),
    AUTRE("Autre");

    public final String libelle;
    TypeCategorie(String libelle) { this.libelle = libelle; }
    @Override public String toString() { return libelle; }
}

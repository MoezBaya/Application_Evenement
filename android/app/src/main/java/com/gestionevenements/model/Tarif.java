package com.gestionevenements.model;

public class Tarif {
    public String libelle;
    public double prix;

    public Tarif() {
    }

    public Tarif(String libelle, double prix) {
        this.libelle = libelle;
        this.prix = prix;
    }
}

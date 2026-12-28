package com.gestionevenements.data.remote.dto;

public class InscriptionRequete {
    public final String nomComplet;
    public final String email;
    public final String motDePasse;

    public InscriptionRequete(String nomComplet, String email, String motDePasse) {
        this.nomComplet = nomComplet;
        this.email = email;
        this.motDePasse = motDePasse;
    }
}

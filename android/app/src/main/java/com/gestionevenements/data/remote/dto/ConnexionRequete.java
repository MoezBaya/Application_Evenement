package com.gestionevenements.data.remote.dto;

/** Identifiants envoyés au serveur. */
public class ConnexionRequete {
    public final String email;
    public final String motDePasse;

    public ConnexionRequete(String email, String motDePasse) {
        this.email = email;
        this.motDePasse = motDePasse;
    }
}

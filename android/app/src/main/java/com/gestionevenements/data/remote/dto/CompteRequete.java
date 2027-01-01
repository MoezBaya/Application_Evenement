package com.gestionevenements.data.remote.dto;

public class CompteRequete {
    public final String role;
    public final boolean bloque;

    public CompteRequete(String role, boolean bloque) {
        this.role = role;
        this.bloque = bloque;
    }
}

package com.gestionevenements.data.remote.dto;

import com.gestionevenements.model.Role;

public class InscriptionRequete {
    public final String nomComplet, email, motDePasse, codeAdmin;
    public final Role role;

    public InscriptionRequete(String nomComplet, String email, String motDePasse,
                              Role role, String codeAdmin) {
        this.nomComplet = nomComplet;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.codeAdmin = codeAdmin;
    }
}
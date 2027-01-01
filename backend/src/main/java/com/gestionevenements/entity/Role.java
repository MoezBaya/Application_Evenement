package com.gestionevenements.entity;

public enum Role {
    UTILISATEUR, ORGANISATEUR, ADMIN, SUPER_ADMIN;

    public boolean estAdmin() {
        return this == ADMIN || this == SUPER_ADMIN;
    }
}

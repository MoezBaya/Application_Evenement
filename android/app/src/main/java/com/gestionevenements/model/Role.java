package com.gestionevenements.model;

public enum Role {
        UTILISATEUR("Participant"), ORGANISATEUR("Organisateur"), ADMIN("Administrateur");

        private final String libelle;
        Role(String libelle) { this.libelle = libelle; }
        @Override public String toString() { return libelle; }

}

package com.gestionevenements.model;

public enum Ville {
        TUNIS("Tunis"), ARIANA("Ariana"), BEN_AROUS("Ben Arous"), MANOUBA("La Manouba"),
        NABEUL("Nabeul"), ZAGHOUAN("Zaghouan"), BIZERTE("Bizerte"), BEJA("Béja"),
        JENDOUBA("Jendouba"), KEF("Le Kef"), SILIANA("Siliana"), SOUSSE("Sousse"),
        MONASTIR("Monastir"), MAHDIA("Mahdia"), SFAX("Sfax"), KAIROUAN("Kairouan"),
        KASSERINE("Kasserine"), SIDI_BOUZID("Sidi Bouzid"), GABES("Gabès"), MEDENINE("Médenine"),
        TATAOUINE("Tataouine"), GAFSA("Gafsa"), TOZEUR("Tozeur"), KEBILI("Kébili");

        public final String libelle;
        Ville(String libelle) { this.libelle = libelle; }
        @Override public String toString() { return libelle; }
}

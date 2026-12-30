package com.gestionevenements.model;

/** Événement tel que reçu du serveur. Les dates sont au format ISO. */
public class Evenement {
    public long id;
    public String titre;
    public String description;
    public String lieu;
    public String dateDebut;
    public String dateFin;
    public int capacite;
    public long placesRestantes;
    public long categorieId;
    public String categorieNom;
    public long organisateurId;
    public String organisateurNom;
    public String imageUrl;
    public boolean inscrit;
    public Ville ville;
    public boolean favori;
}

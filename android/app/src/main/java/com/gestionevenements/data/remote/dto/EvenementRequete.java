package com.gestionevenements.data.remote.dto;

import com.gestionevenements.model.Ville;

/** Données d'un événement à créer ou modifier. */
public class EvenementRequete {
    public String titre;
    public String description;
    public String lieu;
    public String dateDebut;
    public String dateFin;
    public int capacite;
    public long categorieId;
    public String imageUrl;
    public Ville ville;
}

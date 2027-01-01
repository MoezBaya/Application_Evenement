package com.gestionevenements.model;

import java.util.ArrayList;
import java.util.List;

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

    public List<Tarif> tarifs = new ArrayList<>();
    public List<Seance> seances = new ArrayList<>();
    public String prochaineDate;
    public Integer maxParCommande;
    public Integer remise;
    public List<String> imageUrls = new ArrayList<>();
    public double noteMoyenne;
    public long nbAvis;
    public boolean nouveau;

    // La prochaine séance, ou la date de début pour le cache hors-ligne
    public String prochaine() {
        return prochaineDate != null ? prochaineDate : dateDebut;
    }

    // Prix le plus bas après remise, 0 si gratuit
    public double prixMinimum() {
        double min = -1;
        for (Tarif tarif : tarifs) {
            if (min < 0 || tarif.prix < min) {
                min = tarif.prix;
            }
        }
        return min < 0 ? 0 : min * (100 - (remise == null ? 0 : remise)) / 100;
    }
}

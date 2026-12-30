package com.gestionevenements.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.gestionevenements.model.Evenement;
import com.gestionevenements.model.Ville;

@Entity(tableName = "evenements")
public class EvenementEntity {

    @PrimaryKey
    public long id;
    public String titre;
    public String lieu;
    public String dateDebut;
    public String imageUrl;
    public String dateFin;
    public int capacite;
    public long placesRestantes;
    public long categorieId;
    public String categorieNom;
    public String ville;
    public boolean inscrit;
    public boolean favori;

    public static EvenementEntity depuis(Evenement evenement) {
        EvenementEntity entite = new EvenementEntity();
        entite.id = evenement.id;
        entite.titre = evenement.titre;
        entite.lieu = evenement.lieu;
        entite.dateDebut = evenement.dateDebut;
        entite.imageUrl = evenement.imageUrl;
        entite.dateFin = evenement.dateFin;
        entite.capacite = evenement.capacite;
        entite.placesRestantes = evenement.placesRestantes;
        entite.categorieId = evenement.categorieId;
        entite.categorieNom = evenement.categorieNom;
        entite.ville = evenement.ville != null ? evenement.ville.name() : null;
        entite.inscrit = evenement.inscrit;
        entite.favori = evenement.favori;
        return entite;
    }

    public Evenement versModele() {
        Evenement evenement = new Evenement();
        evenement.id = id;
        evenement.titre = titre;
        evenement.lieu = lieu;
        evenement.dateDebut = dateDebut;
        evenement.imageUrl = imageUrl;
        evenement.dateFin = dateFin;
        evenement.capacite = capacite;
        evenement.placesRestantes = placesRestantes;
        evenement.categorieId = categorieId;
        evenement.categorieNom = categorieNom;
        evenement.ville = ville != null ? Ville.valueOf(ville) : null;
        evenement.inscrit = inscrit;
        evenement.favori = favori;
        return evenement;
    }
}

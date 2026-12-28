package com.gestionevenements.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.gestionevenements.model.Evenement;

@Entity(tableName = "evenements")
public class EvenementEntity {

    @PrimaryKey
    public long id;
    public String titre;
    public String lieu;
    public String dateDebut;
    public String imageUrl;

    public static EvenementEntity depuis(Evenement evenement) {
        EvenementEntity entite = new EvenementEntity();
        entite.id = evenement.id;
        entite.titre = evenement.titre;
        entite.lieu = evenement.lieu;
        entite.dateDebut = evenement.dateDebut;
        entite.imageUrl = evenement.imageUrl;
        return entite;
    }

    public Evenement versModele() {
        Evenement evenement = new Evenement();
        evenement.id = id;
        evenement.titre = titre;
        evenement.lieu = lieu;
        evenement.dateDebut = dateDebut;
        evenement.imageUrl = imageUrl;
        return evenement;
    }
}

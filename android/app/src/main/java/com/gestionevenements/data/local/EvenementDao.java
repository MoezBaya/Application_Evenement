package com.gestionevenements.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

@Dao
public abstract class EvenementDao {

    @Query("SELECT * FROM evenements ORDER BY dateDebut")
    public abstract List<EvenementEntity> lister();

    @Query("DELETE FROM evenements")
    public abstract void vider();

    @Insert
    public abstract void inserer(List<EvenementEntity> evenements);

    @Transaction
    public void remplacer(List<EvenementEntity> evenements) {
        vider();
        inserer(evenements);
    }
}

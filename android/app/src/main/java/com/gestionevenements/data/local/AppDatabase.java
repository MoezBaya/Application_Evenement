package com.gestionevenements.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {EvenementEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract EvenementDao evenementDao();

    public static synchronized AppDatabase getInstance(Context contexte) {
        if (instance == null) {
            instance = Room.databaseBuilder(contexte.getApplicationContext(),
                    AppDatabase.class, "cache_evenements")
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}

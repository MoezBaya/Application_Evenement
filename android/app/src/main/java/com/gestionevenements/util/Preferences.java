package com.gestionevenements.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class Preferences {

    private final SharedPreferences preferences;
    private final String cleFavoris;

    public Preferences(Context contexte) {
        preferences = contexte.getApplicationContext()
                .getSharedPreferences("preferences", Context.MODE_PRIVATE);
        cleFavoris = "favoris_" + new SessionManager(contexte).getUtilisateurId();
    }

    public boolean estFavori(long id) {
        return favoris().contains(String.valueOf(id));
    }

    public void basculerFavori(long id) {
        Set<String> copie = new HashSet<>(favoris());
        if (!copie.remove(String.valueOf(id))) {
            copie.add(String.valueOf(id));
        }
        preferences.edit().putStringSet(cleFavoris, copie).apply();
    }

    private Set<String> favoris() {
        return preferences.getStringSet(cleFavoris, new HashSet<>());
    }

    // Chaîne vide : toutes les villes
    public String getVille() {
        return preferences.getString("ville", "");
    }

    public void setVille(String ville) {
        preferences.edit().putString("ville", ville).apply();
    }

    // "Tunis, Cité de la culture" donne "Tunis"
    public static String villeDe(String lieu) {
        return lieu == null ? "" : lieu.split(",", 2)[0].trim();
    }
}

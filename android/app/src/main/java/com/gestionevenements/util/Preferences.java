package com.gestionevenements.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class Preferences {

    private final SharedPreferences preferences;

    public Preferences(Context contexte) {
        preferences = contexte.getApplicationContext()
                .getSharedPreferences("preferences", Context.MODE_PRIVATE);
    }

    public String getVille() { return preferences.getString("ville", ""); }

    public void setVille(String ville) {
        preferences.edit().putString("ville", ville).apply();
    }

}

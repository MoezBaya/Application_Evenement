package com.gestionevenements.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.gestionevenements.data.remote.dto.ConnexionReponse;

public class SessionManager {

    private final SharedPreferences preferences;

    public SessionManager(Context contexte) {
        preferences = contexte.getApplicationContext()
                .getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void enregistrer(ConnexionReponse reponse) {
        preferences.edit()
                .putString("token", reponse.token)
                .putLong("utilisateurId", reponse.utilisateurId)
                .putString("role", reponse.role)
                .putString("nomComplet", reponse.nomComplet)
                .putString("email", reponse.email)
                .apply();
    }

    public String getNomComplet() {
        return preferences.getString("nomComplet", "");
    }

    public String getEmail() {
        return preferences.getString("email", "");
    }

    public String getRole() {
        return preferences.getString("role", "");
    }

    public long getUtilisateurId() {
        return preferences.getLong("utilisateurId", -1);
    }

    public String getToken() {
        return preferences.getString("token", null);
    }

    public boolean estConnecte() {
        return getToken() != null;
    }

    public boolean estAdmin() {
        return Constantes.ROLE_ADMIN.equals(getRole()) || estSuperAdmin();
    }

    public boolean estSuperAdmin() {
        return "SUPER_ADMIN".equals(getRole());
    }

    public boolean peutCreer() {
        String role = preferences.getString("role", null);
        return Constantes.ROLE_ORGANISATEUR.equals(role) || estAdmin();
    }

    public boolean peutGerer(long organisateurId) {
        return estAdmin() || (peutCreer()
                && preferences.getLong("utilisateurId", -1) == organisateurId);
    }

    public void deconnecter() {
        preferences.edit().clear().apply();
    }
}

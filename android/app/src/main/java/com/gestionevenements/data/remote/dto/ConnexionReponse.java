package com.gestionevenements.data.remote.dto;

import com.gestionevenements.model.Utilisateur;

/** Réponse de connexion : le profil et le token. */
public class ConnexionReponse extends Utilisateur {
    public String token;
}

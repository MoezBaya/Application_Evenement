package com.gestionevenements.data.repository;

import android.content.Context;
import com.gestionevenements.data.remote.ApiService;
import com.gestionevenements.data.remote.RetrofitClient;
import com.gestionevenements.data.remote.dto.*;
import com.gestionevenements.util.SessionManager;

public class AuthRepository {

    private final Context contexte;
    private final ApiService api;
    private final SessionManager session;

    public AuthRepository(Context contexte) {
        this.contexte = contexte.getApplicationContext();
        this.api = RetrofitClient.getApi(contexte);
        this.session = new SessionManager(contexte);
    }

    public void connecter(String email, String motDePasse, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.connexion(new ConnexionRequete(email, motDePasse)),
                new Rappel<ConnexionReponse>() {
                    @Override
                    public void succes(ConnexionReponse reponse) {
                        session.enregistrer(reponse);
                        rappel.succes(null);
                    }

                    @Override
                    public void erreur(String message, int code) {
                        rappel.erreur(message, code);
                    }
                });
    }

    public void inscrire(InscriptionRequete requete, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.inscription(requete), rappel);
    }
}

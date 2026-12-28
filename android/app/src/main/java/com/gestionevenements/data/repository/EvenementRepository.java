package com.gestionevenements.data.repository;

import android.content.Context;
import com.gestionevenements.data.local.AppDatabase;
import com.gestionevenements.data.local.EvenementDao;
import com.gestionevenements.data.local.EvenementEntity;
import com.gestionevenements.data.remote.ApiService;
import com.gestionevenements.data.remote.RetrofitClient;
import com.gestionevenements.data.remote.dto.EvenementRequete;
import com.gestionevenements.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EvenementRepository {

    private static final ExecutorService FIL_LOCAL = Executors.newSingleThreadExecutor();

    private final Context contexte;
    private final ApiService api;
    private final EvenementDao dao;

    public EvenementRepository(Context contexte) {
        this.contexte = contexte.getApplicationContext();
        this.api = RetrofitClient.getApi(contexte);
        this.dao = AppDatabase.getInstance(contexte).evenementDao();
    }

    public void lister(Rappel<List<Evenement>> rappel) {
        AppelApi.executer(contexte, api.listerEvenements(), new Rappel<List<Evenement>>() {
            @Override
            public void succes(List<Evenement> evenements) {
                mettreEnCache(evenements);
                rappel.succes(evenements);
            }

            @Override
            public void erreur(String message, int code) {
                rappel.erreur(message, code);
            }
        });
    }

    private void mettreEnCache(List<Evenement> evenements) {
        List<EvenementEntity> entites = new ArrayList<>();
        for (Evenement evenement : evenements) {
            entites.add(EvenementEntity.depuis(evenement));
        }
        FIL_LOCAL.execute(() -> dao.remplacer(entites));
    }

    // Le rappel est exécuté hors du fil principal : utiliser postValue
    public void lireCache(Rappel<List<Evenement>> rappel) {
        FIL_LOCAL.execute(() -> {
            List<Evenement> evenements = new ArrayList<>();
            for (EvenementEntity entite : dao.lister()) {
                evenements.add(entite.versModele());
            }
            rappel.succes(evenements);
        });
    }

    public void viderCache() {
        FIL_LOCAL.execute(dao::vider);
    }

    public void detail(long id, Rappel<Evenement> rappel) {
        AppelApi.executer(contexte, api.detailEvenement(id), rappel);
    }

    // id égal à 0 : création, sinon modification
    public void enregistrer(long id, EvenementRequete requete, Rappel<Evenement> rappel) {
        AppelApi.executer(contexte, id == 0
                ? api.creerEvenement(requete)
                : api.modifierEvenement(id, requete), rappel);
    }

    public void supprimer(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.supprimerEvenement(id), rappel);
    }

    public void sinscrire(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.sinscrire(id), rappel);
    }

    public void annulerInscription(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.annulerInscription(id), rappel);
    }

    public void participants(long id, Rappel<List<Inscription>> rappel) {
        AppelApi.executer(contexte, api.participants(id), rappel);
    }

    public void mesInscriptions(Rappel<List<Evenement>> rappel) {
        AppelApi.executer(contexte, api.mesInscriptions(), rappel);
    }

    public void categories(Rappel<List<Categorie>> rappel) {
        AppelApi.executer(contexte, api.categories(), rappel);
    }
}

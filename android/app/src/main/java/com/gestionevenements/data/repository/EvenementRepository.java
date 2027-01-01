package com.gestionevenements.data.repository;

import com.gestionevenements.model.Avis;
import com.gestionevenements.model.Compte;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.data.remote.dto.AvisRequete;
import com.gestionevenements.data.remote.dto.CompteRequete;
import com.gestionevenements.data.remote.dto.ReservationRequete;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.DownsampleStrategy;
import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import com.gestionevenements.data.remote.dto.ImageReponse;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.ExecutionException;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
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

    public void sinscrire(long id, ReservationRequete requete, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.sinscrire(id, requete), rappel);
    }

    public void annulerInscription(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.annulerInscription(id), rappel);
    }

    public void participants(long id, Rappel<List<Inscription>> rappel) {
        AppelApi.executer(contexte, api.participants(id), rappel);
    }

    public void mesInscriptions(Rappel<List<Reservation>> rappel) {
        AppelApi.executer(contexte, api.mesInscriptions(), rappel);
    }

    public void categories(Rappel<List<Categorie>> rappel) {
        AppelApi.executer(contexte, api.categories(), rappel);
    }

    // id égal à 0 : création, sinon modification
    public void enregistrerCategorie(long id, CategorieRequete requete, Rappel<Categorie> rappel) {
        AppelApi.executer(contexte, id == 0
                ? api.creerCategorie(requete)
                : api.modifierCategorie(id, requete), rappel);
    }

    public void supprimerCategorie(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.supprimerCategorie(id), rappel);
    }

    // Réduit la photo choisie (orientation comprise) puis l'envoie au serveur
    public void envoyerImage(Uri photo, Rappel<ImageReponse> rappel) {
        FIL_LOCAL.execute(() -> {
            try {
                Bitmap image = Glide.with(contexte).asBitmap().load(photo)
                        .downsample(DownsampleStrategy.CENTER_INSIDE)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .skipMemoryCache(true)
                        .submit(1600, 1600)
                        .get();
                ByteArrayOutputStream flux = new ByteArrayOutputStream();
                image.compress(Bitmap.CompressFormat.JPEG, 85, flux);
                MultipartBody.Part fichier = MultipartBody.Part.createFormData("fichier", "photo.jpg",
                        RequestBody.create(flux.toByteArray(), MediaType.get("image/jpeg")));
                AppelApi.executer(contexte, api.envoyerImage(fichier), rappel);
            } catch (ExecutionException | InterruptedException e) {
                new Handler(Looper.getMainLooper()).post(() ->
                        rappel.erreur(contexte.getString(R.string.image_illisible), -1));
            }
        });
    }

    public void basculerFavori(long id, boolean favori, Rappel<Void> rappel) {
        AppelApi.executer(contexte, favori ? api.retirerFavori(id) : api.ajouterFavori(id), rappel);
    }

    public void avis(long id, Rappel<List<Avis>> rappel) {
        AppelApi.executer(contexte, api.avis(id), rappel);
    }

    public void donnerAvis(long id, AvisRequete requete, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.donnerAvis(id, requete), rappel);
    }

    public void supprimerAvis(long id, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.supprimerAvis(id), rappel);
    }

    public void comptes(Rappel<List<Compte>> rappel) {
        AppelApi.executer(contexte, api.comptes(), rappel);
    }

    public void modifierCompte(long id, CompteRequete requete, Rappel<Void> rappel) {
        AppelApi.executer(contexte, api.modifierCompte(id, requete), rappel);
    }
}

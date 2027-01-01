package com.gestionevenements.data.remote;

import com.gestionevenements.model.Avis;
import com.gestionevenements.model.Compte;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.data.remote.dto.AvisRequete;
import com.gestionevenements.data.remote.dto.CompteRequete;
import com.gestionevenements.data.remote.dto.ReservationRequete;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import com.gestionevenements.data.remote.dto.ImageReponse;
import okhttp3.MultipartBody;
import retrofit2.http.Multipart;
import retrofit2.http.Part;
import com.gestionevenements.data.remote.dto.*;
import com.gestionevenements.model.*;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @POST("api/auth/inscription")
    Call<Void> inscription(@Body InscriptionRequete requete);

    @POST("api/evenements/{id}/favori")
    Call<Void> ajouterFavori(@Path("id") long id);
    @DELETE("api/evenements/{id}/favori")
    Call<Void> retirerFavori(@Path("id") long id);

    @POST("api/auth/connexion")
    Call<ConnexionReponse> connexion(@Body ConnexionRequete requete);

    @GET("api/evenements")
    Call<List<Evenement>> listerEvenements();

    @GET("api/evenements/{id}")
    Call<Evenement> detailEvenement(@Path("id") long id);

    @POST("api/evenements")
    Call<Evenement> creerEvenement(@Body EvenementRequete requete);

    @PUT("api/evenements/{id}")
    Call<Evenement> modifierEvenement(@Path("id") long id, @Body EvenementRequete requete);

    @DELETE("api/evenements/{id}")
    Call<Void> supprimerEvenement(@Path("id") long id);

    @POST("api/evenements/{id}/inscription")
    Call<Void> sinscrire(@Path("id") long id, @Body ReservationRequete requete);

    @DELETE("api/evenements/{id}/inscription")
    Call<Void> annulerInscription(@Path("id") long id);

    @GET("api/evenements/{id}/participants")
    Call<List<Inscription>> participants(@Path("id") long id);

    @GET("api/mes-inscriptions")
    Call<List<Reservation>> mesInscriptions();

    @GET("api/categories")
    Call<List<Categorie>> categories();

    @POST("api/categories")
    Call<Categorie> creerCategorie(@Body CategorieRequete requete);

    @PUT("api/categories/{id}")
    Call<Categorie> modifierCategorie(@Path("id") long id, @Body CategorieRequete requete);

    @DELETE("api/categories/{id}")
    Call<Void> supprimerCategorie(@Path("id") long id);

    @Multipart
    @POST("api/images")
    Call<ImageReponse> envoyerImage(@Part MultipartBody.Part fichier);

    @GET("api/evenements/{id}/avis")
    Call<List<Avis>> avis(@Path("id") long id);

    @POST("api/evenements/{id}/avis")
    Call<Void> donnerAvis(@Path("id") long id, @Body AvisRequete requete);

    @DELETE("api/avis/{id}")
    Call<Void> supprimerAvis(@Path("id") long id);

    @GET("api/utilisateurs")
    Call<List<Compte>> comptes();

    @PUT("api/utilisateurs/{id}")
    Call<Void> modifierCompte(@Path("id") long id, @Body CompteRequete requete);
}

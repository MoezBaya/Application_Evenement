package com.gestionevenements.data.repository;

import android.content.Context;
import androidx.annotation.NonNull;
import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.ErreurReponse;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

final class AppelApi {

    private AppelApi() {}

    static <T> void executer(Context contexte, Call<T> appel, Rappel<T> rappel) {
        appel.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> reponse) {
                if (reponse.isSuccessful()) {
                    rappel.succes(reponse.body());
                } else {
                    rappel.erreur(lireMessage(contexte, reponse), reponse.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                rappel.erreur(contexte.getString(R.string.erreur_reseau), 0);
            }
        });
    }

    private static String lireMessage(Context contexte, Response<?> reponse) {
        try (ResponseBody corps = reponse.errorBody()) {
            if (corps != null) {
                ErreurReponse erreur = new Gson().fromJson(corps.string(), ErreurReponse.class);
                if (erreur != null && erreur.message != null) {
                    return erreur.message;
                }
            }
        } catch (IOException | JsonParseException e) {
        }
        return contexte.getString(R.string.erreur_serveur);
    }
}

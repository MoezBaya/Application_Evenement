package com.gestionevenements.data.remote;

import android.content.Context;
import com.gestionevenements.util.Constantes;
import com.gestionevenements.util.SessionManager;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static ApiService api;

    private RetrofitClient() {
    }

    public static synchronized ApiService getApi(Context contexte) {
        if (api == null) {
            api = creerApi(new SessionManager(contexte));
        }
        return api;
    }

    private static ApiService creerApi(SessionManager session) {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chaine -> {
                    Request.Builder requete = chaine.request().newBuilder();
                    if (session.estConnecte()) {
                        requete.header("Authorization", "Bearer " + session.getToken());
                    }
                    return chaine.proceed(requete.build());
                })
                .build();

        return new Retrofit.Builder()
                .baseUrl(Constantes.URL_API)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }
}

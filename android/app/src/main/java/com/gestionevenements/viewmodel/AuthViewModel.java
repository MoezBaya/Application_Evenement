package com.gestionevenements.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.gestionevenements.data.remote.dto.InscriptionRequete;
import com.gestionevenements.data.repository.AuthRepository;
import com.gestionevenements.data.repository.Rappel;
import com.gestionevenements.model.Role;

public class AuthViewModel extends BaseViewModel {

    private final AuthRepository repository;
    private final MutableLiveData<Boolean> succes = new MutableLiveData<>(false);

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository(application);
    }

    public void inscrire(String nom, String email, String motDePasse, Role role, String codeAdmin) {
        debut();
        repository.inscrire(new InscriptionRequete(nom, email, motDePasse, role, codeAdmin), rappel());
    }

    public LiveData<Boolean> getSucces() {
        return succes;
    }

    public void connecter(String email, String motDePasse) {
        debut();
        repository.connecter(email, motDePasse, rappel());
    }

    public void inscrire(String nom, String email, String motDePasse , String codeAdmin , Role role) {
        debut();
        repository.inscrire(new InscriptionRequete(nom, email, motDePasse, role, codeAdmin), rappel());
    }

    private Rappel<Void> rappel() {
        return new Rappel<Void>() {
            @Override
            public void succes(Void rien) {
                fin();
                succes.setValue(true);
            }

            @Override
            public void erreur(String message, int code) {
                fin();
                afficher(message);
            }
        };
    }
}

package com.gestionevenements.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public abstract class BaseViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> chargement = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> sessionExpiree = new MutableLiveData<>(false);
    private int requetesEnCours = 0;

    protected BaseViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getChargement() {
        return chargement;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<Boolean> getSessionExpiree() {
        return sessionExpiree;
    }

    public void effacerMessage() {
        message.setValue(null);
    }

    protected void debut() {
        requetesEnCours++;
        chargement.setValue(true);
    }

    protected void fin() {
        requetesEnCours--;
        chargement.setValue(requetesEnCours > 0);
    }

    protected void afficher(int texteId) {
        message.setValue(getApplication().getString(texteId));
    }

    protected void afficher(String texte) {
        message.setValue(texte);
    }

    protected void signalerSessionExpiree() {
        sessionExpiree.setValue(true);
    }
}

package com.gestionevenements.viewmodel;

import android.net.Uri;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.EvenementRequete;
import com.gestionevenements.data.repository.EvenementRepository;
import com.gestionevenements.data.repository.Rappel;
import com.gestionevenements.model.*;
import java.util.List;
import java.util.function.Consumer;

public class EvenementViewModel extends BaseViewModel {

    private final EvenementRepository repository;
    private final MutableLiveData<List<Evenement>> evenements = new MutableLiveData<>();
    private final MutableLiveData<Evenement> evenement = new MutableLiveData<>();
    private final MutableLiveData<List<Categorie>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Inscription>> participants = new MutableLiveData<>();
    private final MutableLiveData<List<Evenement>> inscriptions = new MutableLiveData<>();
    private final MutableLiveData<String> imageEnvoyee = new MutableLiveData<>();
    private final MutableLiveData<Boolean> termine = new MutableLiveData<>(false);

    public EvenementViewModel(@NonNull Application application) {
        super(application);
        repository = new EvenementRepository(application);
    }

    public LiveData<List<Evenement>> getEvenements() { return evenements; }
    public LiveData<Evenement> getEvenement() { return evenement; }
    public LiveData<List<Categorie>> getCategories() { return categories; }
    public LiveData<List<Inscription>> getParticipants() { return participants; }
    public LiveData<List<Evenement>> getInscriptions() { return inscriptions; }
    // Chemin de la dernière image envoyée au serveur
    public LiveData<String> getImageEnvoyee() { return imageEnvoyee; }
    // Vrai quand l'écran peut se fermer (enregistrement ou suppression)
    public LiveData<Boolean> getTermine() { return termine; }

    public void chargerEvenements() {
        debut();
        repository.lister(new Rappel<List<Evenement>>() {
            @Override
            public void succes(List<Evenement> liste) {
                fin();
                evenements.setValue(liste);
            }

            @Override
            public void erreur(String message, int code) {
                fin();
                if (code == 0) {
                    chargerCache();
                } else {
                    traiterErreur(message, code);
                }
            }
        });
    }

    private void chargerCache() {
        afficher(R.string.hors_ligne);
        repository.lireCache(new Rappel<List<Evenement>>() {
            @Override
            public void succes(List<Evenement> liste) {
                evenements.postValue(liste);
            }

            @Override
            public void erreur(String message, int code) {
                // La lecture locale ne renvoie pas d'erreur réseau
            }
        });
    }

    public void chargerDetail(long id) {
        debut();
        repository.detail(id, rappel(evenement::setValue));
    }

    public void chargerCategories() {
        debut();
        repository.categories(rappel(categories::setValue));
    }

    public void chargerParticipants(long id) {
        debut();
        repository.participants(id, rappel(participants::setValue));
    }

    public void chargerMesInscriptions() {
        debut();
        repository.mesInscriptions(rappel(inscriptions::setValue));
    }

    public void sinscrire(long id) {
        debut();
        repository.sinscrire(id, rappel(rien -> {
            afficher(R.string.inscription_reussie);
            chargerDetail(id);
        }));
    }

    // "ensuite" recharge l'écran appelant
    public void annulerInscription(long id, Runnable ensuite) {
        debut();
        repository.annulerInscription(id, rappel(rien -> {
            afficher(R.string.inscription_annulee);
            ensuite.run();
        }));
    }

    public void enregistrer(long id, EvenementRequete requete) {
        debut();
        repository.enregistrer(id, requete, rappel(resultat -> {
            afficher(R.string.evenement_enregistre);
            termine.setValue(true);
        }));
    }

    public void supprimer(long id) {
        debut();
        repository.supprimer(id, rappel(rien -> {
            afficher(R.string.evenement_supprime);
            termine.setValue(true);
        }));
    }

    public void envoyerImage(Uri photo) {
        debut();
        repository.envoyerImage(photo, rappel(reponse -> imageEnvoyee.setValue(reponse.url)));
    }

    public void enregistrerCategorie(long id, CategorieRequete requete) {
        debut();
        repository.enregistrerCategorie(id, requete, rappel(resultat -> {
            afficher(R.string.categorie_enregistree);
            termine.setValue(true);
        }));
    }

    public void supprimerCategorie(long id) {
        debut();
        repository.supprimerCategorie(id, rappel(rien -> {
            afficher(R.string.categorie_supprimee);
            chargerCategories();
        }));
    }

    public void viderCache() {
        repository.viderCache();
    }

    private <T> Rappel<T> rappel(Consumer<T> action) {
        return new Rappel<T>() {
            @Override
            public void succes(T donnees) {
                fin();
                action.accept(donnees);
            }

            @Override
            public void erreur(String message, int code) {
                fin();
                traiterErreur(message, code);
            }
        };
    }

    private void traiterErreur(String message, int code) {
        if (code == 401) {
            signalerSessionExpiree();
        } else {
            afficher(message);
        }
    }

    public void basculerFavori(long id, boolean favori, Runnable ensuite) {
        debut();
        repository.basculerFavori(id, favori, rappel(rien -> ensuite.run()));
    }

    public void sinscrire(long id, Runnable ensuite) {
        debut();
        repository.sinscrire(id, rappel(rien -> {
            afficher(R.string.inscription_reussie);
            ensuite.run();
        }));
    }
}

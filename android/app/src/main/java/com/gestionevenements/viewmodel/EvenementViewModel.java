package com.gestionevenements.viewmodel;

import com.gestionevenements.model.Avis;
import com.gestionevenements.model.Compte;
import com.gestionevenements.model.Reservation;
import com.gestionevenements.data.remote.dto.AvisRequete;
import com.gestionevenements.data.remote.dto.CompteRequete;
import com.gestionevenements.data.remote.dto.ReservationRequete;
import android.net.Uri;
import com.gestionevenements.data.remote.dto.CategorieRequete;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.gestionevenements.R;
import com.gestionevenements.data.remote.dto.EvenementRequete;
import com.gestionevenements.data.repository.EvenementRepository;
import com.gestionevenements.data.repository.Rappel;
import com.gestionevenements.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EvenementViewModel extends BaseViewModel {

    private final EvenementRepository repository;
    private final MutableLiveData<List<Evenement>> evenements = new MutableLiveData<>();
    private final MutableLiveData<Evenement> evenement = new MutableLiveData<>();
    private final MutableLiveData<List<Categorie>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Inscription>> participants = new MutableLiveData<>();
    private final MutableLiveData<List<Reservation>> inscriptions = new MutableLiveData<>();
    private final MutableLiveData<String> imageEnvoyee = new MutableLiveData<>();
    private final MutableLiveData<Boolean> termine = new MutableLiveData<>(false);

    private final MutableLiveData<List<Avis>> avis = new MutableLiveData<>();
    private final MutableLiveData<List<Compte>> comptes = new MutableLiveData<>();

    public EvenementViewModel(@NonNull Application application) {
        super(application);
        repository = new EvenementRepository(application);
    }

    public LiveData<List<Evenement>> getEvenements() { return evenements; }
    public LiveData<Evenement> getEvenement() { return evenement; }
    public LiveData<List<Categorie>> getCategories() { return categories; }
    public LiveData<List<Inscription>> getParticipants() { return participants; }
    public LiveData<List<Reservation>> getInscriptions() { return inscriptions; }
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

    public LiveData<List<Evenement>> getEvenementsInscrits() {
        return Transformations.map(inscriptions, reservations -> {
            List<Evenement> resultat = new ArrayList<>();
            if (reservations != null) {
                for (Reservation r : reservations) {
                    if (r.evenement != null) {
                        resultat.add(r.evenement);
                    }
                }
            }
            return resultat;
        });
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

    public void reserver(long id, ReservationRequete requete) {
        debut();
        repository.sinscrire(id, requete, rappel(rien -> {
            afficher(R.string.inscription_reussie);
            termine.setValue(true);
        }));
    }

    public LiveData<List<Avis>> getAvis() { return avis; }
    public LiveData<List<Compte>> getComptes() { return comptes; }

    public void chargerAvis(long id) {
        debut();
        repository.avis(id, rappel(avis::setValue));
    }

    public void donnerAvis(long id, AvisRequete requete, Runnable ensuite) {
        debut();
        repository.donnerAvis(id, requete, rappel(rien -> ensuite.run()));
    }

    public void supprimerAvis(long id, Runnable ensuite) {
        debut();
        repository.supprimerAvis(id, rappel(rien -> ensuite.run()));
    }

    public void chargerComptes() {
        debut();
        repository.comptes(rappel(comptes::setValue));
    }

    public void modifierCompte(long id, CompteRequete requete) {
        debut();
        repository.modifierCompte(id, requete, rappel(rien -> chargerComptes()));
    }
}

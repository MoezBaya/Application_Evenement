package com.gestionevenements.data.repository;

public interface Rappel<T> {
    void succes(T donnees);

    void erreur(String message, int code);
}

package com.gestionevenements.service;

import com.gestionevenements.entity.*;
import com.gestionevenements.repository.FavoriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriService {
    private final FavoriRepository favoriRepository;
    private final EvenementService evenementService;

    public void ajouter(Long evenementId, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Evenement evenement = evenementService.trouverEvenement(evenementId);
        if (!favoriRepository.existsByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)) {
            favoriRepository.save(new Favori(utilisateur, evenement));
        }
    }

    public void retirer(Long evenementId, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        favoriRepository.deleteByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId);
    }
}

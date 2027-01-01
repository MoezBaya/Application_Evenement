package com.gestionevenements.service;

import com.gestionevenements.dto.AvisReponse;
import com.gestionevenements.dto.AvisRequete;
import com.gestionevenements.entity.*;
import com.gestionevenements.exception.AccesRefuseException;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.AvisRepository;
import com.gestionevenements.repository.InscriptionRepository;
import com.gestionevenements.util.Horloge;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AvisService {

    private final AvisRepository avisRepository;
    private final InscriptionRepository inscriptionRepository;
    private final EvenementService evenementService;

    @Transactional(readOnly = true)
    public List<AvisReponse> lister(Long evenementId) {
        return avisRepository.findByEvenementIdOrderByDateAvisDesc(evenementId).stream()
                .map(a -> new AvisReponse(a.getId(), a.getUtilisateur().getId(),
                        a.getUtilisateur().getNomComplet(), a.getNote(), a.getCommentaire(),
                        a.getDateAvis()))
                .toList();
    }

    // Un avis par personne : un second envoi remplace le premier
    public void enregistrer(Long evenementId, AvisRequete requete, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Evenement evenement = evenementService.trouverEvenement(evenementId);
        if (!inscriptionRepository.existsByUtilisateurIdAndEvenementIdAndStatut(
                utilisateur.getId(), evenementId, StatutInscription.CONFIRMEE)) {
            throw new RegleMetierException("Réservez d'abord pour donner votre avis");
        }
        Avis avis = avisRepository
                .findByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)
                .orElseGet(Avis::new);
        avis.setUtilisateur(utilisateur);
        avis.setEvenement(evenement);
        avis.setNote(requete.note());
        avis.setCommentaire(requete.commentaire() == null ? "" : requete.commentaire().trim());
        avis.setDateAvis(Horloge.maintenant());
        avisRepository.save(avis);
    }

    public void supprimer(Long avisId, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Avis avis = avisRepository.findById(avisId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Avis introuvable"));
        if (!avis.getUtilisateur().getId().equals(utilisateur.getId())
                && !utilisateur.getRole().estAdmin()) {
            throw new AccesRefuseException("Vous ne pouvez pas supprimer cet avis");
        }
        avisRepository.delete(avis);
    }
}

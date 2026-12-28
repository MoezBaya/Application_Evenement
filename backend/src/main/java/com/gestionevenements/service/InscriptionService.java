package com.gestionevenements.service;

import com.gestionevenements.dto.EvenementReponse;
import com.gestionevenements.dto.ParticipantReponse;
import com.gestionevenements.entity.*;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.EvenementRepository;
import com.gestionevenements.repository.InscriptionRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final EvenementRepository evenementRepository;
    private final EvenementService evenementService;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void sinscrire(Long evenementId, String email) {
        Evenement evenement = evenementRepository.verrouillerParId(evenementId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Événement introuvable"));
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Inscription inscription = inscriptionRepository
                .findByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)
                .orElseGet(Inscription::new);
        verifierInscriptionPossible(evenement, inscription);

        inscription.setUtilisateur(utilisateur);
        inscription.setEvenement(evenement);
        inscription.setStatut(StatutInscription.CONFIRMEE);
        inscription.setDateInscription(LocalDateTime.now());
        inscriptionRepository.save(inscription);
    }

    private void verifierInscriptionPossible(Evenement evenement, Inscription inscription) {
        if (inscription.getStatut() == StatutInscription.CONFIRMEE) {
            throw new RegleMetierException("Vous êtes déjà inscrit à cet événement");
        }
        if (evenement.getDateDebut().isBefore(LocalDateTime.now())) {
            throw new RegleMetierException("Cet événement a déjà commencé");
        }
        long inscrits = inscriptionRepository.countByEvenementIdAndStatut(
                evenement.getId(), StatutInscription.CONFIRMEE);
        if (inscrits >= evenement.getCapacite()) {
            throw new RegleMetierException("Cet événement est complet");
        }
    }

    public void annuler(Long evenementId, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Inscription inscription = inscriptionRepository
                .findByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)
                .filter(i -> i.getStatut() == StatutInscription.CONFIRMEE)
                .orElseThrow(() -> new RessourceNonTrouveeException("Inscription introuvable"));
        inscription.setStatut(StatutInscription.ANNULEE);
    }

    @Transactional(readOnly = true)
    public List<ParticipantReponse> listerParticipants(Long evenementId, String email) {
        Evenement evenement = evenementService.trouverEvenement(evenementId);
        evenementService.verifierDroits(evenement, evenementService.trouverUtilisateur(email));
        return inscriptionRepository
                .findByEvenementIdAndStatut(evenementId, StatutInscription.CONFIRMEE).stream()
                .map(i -> new ParticipantReponse(i.getUtilisateur().getNomComplet(),
                        i.getUtilisateur().getEmail(),
                        i.getStatut().name(),
                        i.getDateInscription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvenementReponse> mesInscriptions(String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        return inscriptionRepository
                .findByUtilisateurIdAndStatut(utilisateur.getId(), StatutInscription.CONFIRMEE)
                .stream()
                .map(Inscription::getEvenement)
                .sorted(Comparator.comparing(Evenement::getDateDebut))
                .map(e -> evenementService.convertir(e, utilisateur))
                .toList();
    }
}

package com.gestionevenements.service;

import com.gestionevenements.dto.*;
import com.gestionevenements.entity.*;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.EvenementRepository;
import com.gestionevenements.repository.InscriptionRepository;
import com.gestionevenements.util.Horloge;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final EvenementRepository evenementRepository;
    private final EvenementService evenementService;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void sinscrire(Long evenementId, ReservationRequete requete, String email) {
        Evenement evenement = evenementRepository.verrouillerParId(evenementId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Événement introuvable"));
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Inscription inscription = inscriptionRepository
                .findByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)
                .orElseGet(Inscription::new);
        if (inscription.getStatut() == StatutInscription.CONFIRMEE) {
            throw new RegleMetierException("Vous avez déjà une réservation pour cet événement");
        }
        LocalDateTime date = requete == null || requete.date() == null
                ? evenement.getDateDebut() : requete.date();
        if (!evenement.seances().contains(date)) {
            throw new RegleMetierException("Cette date n'est pas proposée");
        }
        if (!date.isAfter(Horloge.maintenant())) {
            throw new RegleMetierException("Cette séance a déjà commencé");
        }
        calculerBillets(evenement, requete, inscription);
        if (evenementService.placesPrises(evenement, date) + inscription.personnes()
                > evenement.getCapacite()) {
            throw new RegleMetierException("Il ne reste pas assez de places");
        }
        inscription.setUtilisateur(utilisateur);
        inscription.setEvenement(evenement);
        inscription.setDateSeance(date);
        inscription.setStatut(StatutInscription.CONFIRMEE);
        inscription.setDateInscription(Horloge.maintenant());
        inscription.setMontantRembourse(null);
        inscriptionRepository.save(inscription);
    }

    // Le prix est toujours calculé ici, jamais envoyé par le téléphone
    private void calculerBillets(Evenement evenement, ReservationRequete requete,
                                 Inscription inscription) {
        int total = 0;
        BigDecimal montant = BigDecimal.ZERO;
        List<String> lignes = new ArrayList<>();
        if (evenement.getTarifs().isEmpty()) {
            total = requete == null || requete.nbPersonnes() == null ? 1 : requete.nbPersonnes();
        } else {
            Map<String, Integer> quantites = requete == null || requete.quantites() == null
                    ? Map.of() : requete.quantites();
            for (Tarif tarif : evenement.getTarifs()) {
                Integer q = quantites.get(tarif.getLibelle());
                if (q == null || q == 0) {
                    continue;
                }
                if (q < 0 || q > evenement.getCapacite()) {
                    throw new RegleMetierException("Quantité non valide");
                }
                total += q;
                montant = montant.add(tarif.getPrix().multiply(BigDecimal.valueOf(q)));
                lignes.add(q + " x " + tarif.getLibelle());
            }
        }
        if (total < 1 || total > evenement.getCapacite()) {
            throw new RegleMetierException("Choisissez un nombre de personnes valide");
        }
        Integer max = evenement.getMaxParCommande();
        if (max != null && total > max) {
            throw new RegleMetierException("Maximum " + max + " billets par réservation");
        }
        int remise = evenement.getRemise() == null ? 0 : evenement.getRemise();
        inscription.setNbPersonnes(total);
        inscription.setDetail(lignes.isEmpty() ? total + " personne(s)" : String.join(", ", lignes));
        inscription.setMontant(montant.multiply(BigDecimal.valueOf(100 - remise))
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP));
    }

    /**
     * Pourcentage remboursé en cas d'annulation, ou -1 si l'annulation est impossible.
     * 15 jours ou plus : 90 %, de 5 à 14 jours : 50 %, moins de 5 jours : impossible.
     */
    private int pourcentRemboursement(Inscription i) {
        if (!i.seance().isAfter(Horloge.maintenant())) {
            return -1;
        }
        if (i.montantPaye().signum() == 0) {
            return 0;
        }
        long jours = ChronoUnit.DAYS.between(
                Horloge.maintenant().toLocalDate(), i.seance().toLocalDate());
        return jours >= 15 ? 90 : jours >= 5 ? 50 : -1;
    }

    public void annuler(Long evenementId, String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        Inscription inscription = inscriptionRepository
                .findByUtilisateurIdAndEvenementId(utilisateur.getId(), evenementId)
                .filter(i -> i.getStatut() == StatutInscription.CONFIRMEE)
                .orElseThrow(() -> new RessourceNonTrouveeException("Inscription introuvable"));
        int pourcent = pourcentRemboursement(inscription);
        if (pourcent < 0) {
            throw new RegleMetierException("Annulation impossible à moins de 5 jours de l'événement");
        }
        inscription.setStatut(StatutInscription.ANNULEE);
        inscription.setMontantRembourse(inscription.montantPaye()
                .multiply(BigDecimal.valueOf(pourcent))
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP));
    }

    @Transactional(readOnly = true)
    public List<ParticipantReponse> listerParticipants(Long evenementId, String email) {
        Evenement evenement = evenementService.trouverEvenement(evenementId);
        evenementService.verifierDroits(evenement, evenementService.trouverUtilisateur(email));
        return inscriptionRepository
                .findByEvenementIdAndStatut(evenementId, StatutInscription.CONFIRMEE).stream()
                .map(i -> new ParticipantReponse(i.getUtilisateur().getNomComplet(),
                        i.getUtilisateur().getEmail(), i.getStatut().name(),
                        i.getDateInscription(), i.personnes(), i.getDetail(), i.seance(),
                        i.montantPaye()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationReponse> mesInscriptions(String email) {
        Utilisateur utilisateur = evenementService.trouverUtilisateur(email);
        return inscriptionRepository.findByUtilisateurId(utilisateur.getId()).stream()
                .sorted(Comparator.comparing(Inscription::seance))
                .map(i -> {
                    boolean active = i.getStatut() == StatutInscription.CONFIRMEE;
                    boolean passee = !i.seance().isAfter(Horloge.maintenant());
                    return new ReservationReponse(
                            evenementService.convertir(i.getEvenement(), utilisateur),
                            i.seance(), i.personnes(), i.getDetail(), i.montantPaye(),
                            i.getStatut().name(), i.getMontantRembourse(),
                            active ? pourcentRemboursement(i) : -1,
                            !active || passee);
                })
                .toList();
    }
}

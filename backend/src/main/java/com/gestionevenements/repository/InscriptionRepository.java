package com.gestionevenements.repository;

import com.gestionevenements.entity.Inscription;
import com.gestionevenements.entity.StatutInscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    Optional<Inscription> findByUtilisateurIdAndEvenementId(Long utilisateurId, Long evenementId);

    boolean existsByUtilisateurIdAndEvenementIdAndStatut(
            Long utilisateurId, Long evenementId, StatutInscription statut);

    long countByEvenementIdAndStatut(Long evenementId, StatutInscription statut);

    List<Inscription> findByEvenementIdAndStatut(Long evenementId, StatutInscription statut);

    List<Inscription> findByUtilisateurIdAndStatut(Long utilisateurId, StatutInscription statut);

    List<Inscription> findByUtilisateurId(Long utilisateurId);

    void deleteByEvenementId(Long evenementId);
}

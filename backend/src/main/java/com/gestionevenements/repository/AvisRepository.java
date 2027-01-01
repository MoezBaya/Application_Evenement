package com.gestionevenements.repository;

import com.gestionevenements.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByEvenementIdOrderByDateAvisDesc(Long evenementId);

    Optional<Avis> findByUtilisateurIdAndEvenementId(Long utilisateurId, Long evenementId);

    void deleteByEvenementId(Long evenementId);
}

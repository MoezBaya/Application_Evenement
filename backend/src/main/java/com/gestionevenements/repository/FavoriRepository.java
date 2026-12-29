package com.gestionevenements.repository;

import com.gestionevenements.entity.Favori;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriRepository extends JpaRepository<Favori, Long> {
    boolean existsByUtilisateurIdAndEvenementId(Long utilisateurId, Long evenementId);
    void deleteByUtilisateurIdAndEvenementId(Long utilisateurId, Long evenementId);
    void deleteByEvenementId(Long evenementId);
}

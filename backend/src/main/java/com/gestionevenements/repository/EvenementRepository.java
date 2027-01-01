package com.gestionevenements.repository;

import com.gestionevenements.entity.Evenement;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EvenementRepository extends JpaRepository<Evenement, Long> {

    @Query(value = "select * from evenements where id = :id for update", nativeQuery = true)
    Optional<Evenement> verrouillerParId(@Param("id") Long id);

    boolean existsByCategorieId(Long categorieId);
}
package com.gestionevenements.repository;

import com.gestionevenements.entity.Categorie;
import com.gestionevenements.entity.TypeCategorie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByType(TypeCategorie type);
}

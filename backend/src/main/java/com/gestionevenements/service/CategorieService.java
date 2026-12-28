package com.gestionevenements.service;

import com.gestionevenements.dto.CategorieReponse;
import com.gestionevenements.dto.CategorieRequete;
import com.gestionevenements.entity.Categorie;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.repository.CategorieRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategorieService {

    private final CategorieRepository categorieRepository;

    public List<CategorieReponse> lister() {
        return categorieRepository
                .findAll()
                .stream()
                .map(c -> new CategorieReponse(c.getId(), c.getNom()))
                .toList();
    }

    public CategorieReponse creer(CategorieRequete requete) {
        String nom = requete.nom().trim();
        if (categorieRepository.existsByNomIgnoreCase(nom)) {
            throw new RegleMetierException("Cette catégorie existe déjà");
        }
        Categorie categorie = new Categorie();
        categorie.setNom(nom);
        categorie = categorieRepository.save(categorie);
        return new CategorieReponse(categorie.getId(), categorie.getNom());
    }
}

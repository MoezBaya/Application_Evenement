package com.gestionevenements.service;

import com.gestionevenements.dto.CategorieReponse;
import com.gestionevenements.dto.CategorieRequete;
import com.gestionevenements.entity.Categorie;
import com.gestionevenements.entity.TypeCategorie;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.CategorieRepository;
import com.gestionevenements.repository.EvenementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final EvenementRepository evenementRepository;

    public List<CategorieReponse> lister() {
        return categorieRepository.findAll().stream().map(this::convertir).toList();
    }

    public CategorieReponse creer(CategorieRequete requete) {
        TypeCategorie type = requete.type();
        if (categorieRepository.existsByType(type)) {
            throw new RegleMetierException("Cette catégorie existe déjà");
        }
        return enregistrer(new Categorie(), requete);
    }

    public CategorieReponse modifier(Long id, CategorieRequete requete) {
        TypeCategorie type = requete.type();
        if (!categorieRepository.existsById(id)) {
            throw new RuntimeException(" càtegorie non trouvé ");
        }
        if (categorieRepository.existsByType(type)) {
            throw new RegleMetierException("Cette catégorie existe déjà");
        }
        return enregistrer(trouver(id), requete);
    }

    public void supprimer(Long id) {
        Categorie categorie = trouver(id);
        if (evenementRepository.existsByCategorieId(id)) {
            throw new RegleMetierException("Des événements utilisent cette catégorie");
        }
        categorieRepository.delete(categorie);
    }

    private Categorie trouver(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Catégorie introuvable"));
    }

    private CategorieReponse enregistrer(Categorie categorie, CategorieRequete requete) {
        String imageUrl = requete.imageUrl();
        categorie.setType(requete.type());
        categorie.setImageUrl(imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim());
        return convertir(categorieRepository.save(categorie));
    }

    private CategorieReponse convertir(Categorie c) {
        return new CategorieReponse(c.getId(), c.getImageUrl(), c.getType());
    }

}

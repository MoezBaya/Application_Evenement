package com.gestionevenements.service;

import com.gestionevenements.dto.EvenementReponse;
import com.gestionevenements.dto.EvenementRequete;
import com.gestionevenements.entity.*;
import com.gestionevenements.exception.AccesRefuseException;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.*;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EvenementService {

    private final EvenementRepository evenementRepository;
    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final InscriptionRepository inscriptionRepository;
    private final FavoriRepository favoriRepository;


    @Transactional(readOnly = true)
    public List<EvenementReponse> lister(Long categorieId, LocalDate date, String email) {
        Utilisateur utilisateur = trouverUtilisateur(email);
        return evenementRepository
                .findAll(Sort.by("dateDebut"))
                .stream()
                .filter(e -> categorieId == null || e.getCategorie().getId().equals(categorieId))
                .filter(e -> date == null || e.getDateDebut().toLocalDate().equals(date))
                .map(e -> convertir(e, utilisateur))
                .toList();
    }

    @Transactional(readOnly = true)
    public EvenementReponse detail(Long id, String email) {
        return convertir(trouverEvenement(id), trouverUtilisateur(email));
    }

    public EvenementReponse creer(EvenementRequete requete, String email) {
        Utilisateur organisateur = trouverUtilisateur(email);
        Evenement evenement = new Evenement();
        evenement.setOrganisateur(organisateur);
        remplir(evenement, requete);
        return convertir(evenementRepository.save(evenement), organisateur);
    }

    public EvenementReponse modifier(Long id, EvenementRequete requete, String email) {
        Utilisateur utilisateur = trouverUtilisateur(email);
        Evenement evenement = trouverEvenement(id);
        verifierDroits(evenement, utilisateur);
        if (requete.capacite() < compterInscrits(id)) {
            throw new RegleMetierException("La capacité est inférieure au nombre d'inscrits");
        }
        remplir(evenement, requete);
        return convertir(evenement, utilisateur);
    }

    public void supprimer(Long id, String email) {
        Evenement evenement = trouverEvenement(id);
        verifierDroits(evenement, trouverUtilisateur(email));
        inscriptionRepository.deleteByEvenementId(id);
        evenementRepository.delete(evenement);
        favoriRepository.deleteByEvenementId(id);
    }

    public void verifierDroits(Evenement evenement, Utilisateur utilisateur) {
        boolean proprietaire = evenement.getOrganisateur().getId().equals(utilisateur.getId());
        if (!proprietaire && utilisateur.getRole() != Role.ADMIN) {
            throw new AccesRefuseException("Vous n'êtes pas le propriétaire de cet événement");
        }
    }

    private void remplir(Evenement evenement, EvenementRequete requete) {
        if (!requete.dateFin().isAfter(requete.dateDebut())) {
            throw new RegleMetierException("La date de fin doit être après la date de début");
        }
        Categorie categorie = categorieRepository.findById(requete.categorieId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Catégorie introuvable"));
        evenement.setTitre(requete.titre().trim());
        evenement.setDescription(requete.description().trim());
        evenement.setVille(requete.ville());
        evenement.setDateDebut(requete.dateDebut());
        evenement.setDateFin(requete.dateFin());
        evenement.setCapacite(requete.capacite());
        evenement.setCategorie(categorie);
        evenement.setVille(requete.ville());
        remplacerImage(evenement, requete.imageUrl());

    }

    private void remplacerImage(Evenement evenement, String url) {
        evenement.getImages().clear();
        if (url != null && !url.isBlank()) {
            evenement.getImages().add(new ImageEvenement(evenement, url.trim()));
        }
    }

    public EvenementReponse convertir(Evenement e, Utilisateur utilisateur) {
        boolean inscrit = inscriptionRepository.existsByUtilisateurIdAndEvenementIdAndStatut(
                utilisateur.getId(), e.getId(), StatutInscription.CONFIRMEE);
        String imageUrl = e.getImages().isEmpty()
                ? null
                : e.getImages().get(0).getUrl();
        return new EvenementReponse(
                e.getId(),
                e.getTitre(),
                e.getDescription(),
                e.getVille().name(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getCapacite(),
                e.getCapacite() - compterInscrits(e.getId()),
                e.getCategorie().getId(),
                e.getCategorie().getType().name(),
                e.getOrganisateur().getId(),
                e.getOrganisateur().getNomComplet(),
                imageUrl,
                inscrit,
                e.getVille(),
                favoriRepository.existsByUtilisateurIdAndEvenementId(utilisateur.getId(), e.getId()));
    }

    private long compterInscrits(Long evenementId) {
        return inscriptionRepository.countByEvenementIdAndStatut(
                evenementId, StatutInscription.CONFIRMEE);
    }

    public Evenement trouverEvenement(Long id) {
        return evenementRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Événement introuvable"));
    }

    public Utilisateur trouverUtilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RessourceNonTrouveeException("Utilisateur introuvable"));
    }
}

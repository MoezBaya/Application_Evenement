package com.gestionevenements.service;

import com.gestionevenements.dto.TarifDto;
import com.gestionevenements.dto.SeanceReponse;
import com.gestionevenements.entity.Tarif;
import com.gestionevenements.entity.Avis;
import com.gestionevenements.entity.Inscription;
import com.gestionevenements.entity.ImageEvenement;
import com.gestionevenements.repository.AvisRepository;
import com.gestionevenements.util.Horloge;
import java.time.LocalDateTime;
import java.util.Comparator;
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
    private final AvisRepository avisRepository;


    @Transactional(readOnly = true)
    public List<EvenementReponse> lister(Long categorieId, LocalDate date, String email) {
        Utilisateur utilisateur = trouverUtilisateur(email);
        Long dernier = dernierPublie();
        return evenementRepository
                .findAll(Sort.by("dateDebut"))
                .stream()
                .filter(e -> categorieId == null || e.getCategorie().getId().equals(categorieId))
                .filter(e -> date == null || e.seances().stream()
                        .anyMatch(d -> d.toLocalDate().equals(date)))
                .map(e -> convertir(e, utilisateur, dernier))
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
        for (LocalDateTime seance : evenement.seances()) {
            if (requete.capacite() < placesPrises(evenement, seance)) {
                throw new RegleMetierException("La capacité est inférieure au nombre d'inscrits");
            }
        }
        remplir(evenement, requete);
        return convertir(evenement, utilisateur);
    }

    public void supprimer(Long id, String email) {
        Evenement evenement = trouverEvenement(id);
        verifierDroits(evenement, trouverUtilisateur(email));
        // Supprimer d'abord ce qui référence l'événement
        inscriptionRepository.deleteByEvenementId(id);
        favoriRepository.deleteByEvenementId(id);
        avisRepository.deleteByEvenementId(id);
        evenementRepository.delete(evenement);
    }

    public void verifierDroits(Evenement evenement, Utilisateur utilisateur) {
        boolean proprietaire = evenement.getOrganisateur().getId().equals(utilisateur.getId());
        if (!proprietaire && !utilisateur.getRole().estAdmin()) {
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
        remplirBilletterie(evenement, requete);
        remplacerImages(evenement, requete);
    }

    private void remplirBilletterie(Evenement evenement, EvenementRequete requete) {
        List<TarifDto> tarifs = requete.tarifs() == null ? List.of() : requete.tarifs();
        long noms = tarifs.stream().map(t -> t.libelle().trim().toLowerCase()).distinct().count();
        if (noms != tarifs.size()) {
            throw new RegleMetierException("Deux catégories de billets ont le même nom");
        }
        evenement.getTarifs().clear();
        tarifs.forEach(t -> evenement.getTarifs().add(new Tarif(t.libelle().trim(), t.prix())));
        evenement.getAutresDates().clear();
        if (requete.autresDates() != null) {
            evenement.getAutresDates().addAll(requete.autresDates().stream().distinct().toList());
        }
        evenement.setMaxParCommande(requete.maxParCommande());

        int remise = requete.remise() == null ? 0 : requete.remise();
        if (remise == 0) {
            evenement.setRemise(null);
            evenement.setDatePromo(null);
        } else if (!Integer.valueOf(remise).equals(evenement.getRemise())) {
            evenement.setRemise(remise);
            evenement.setDatePromo(LocalDateTime.now());
        }
    }

    private void remplacerImages(Evenement evenement, EvenementRequete requete) {
        List<String> urls = requete.imageUrls();
        if (urls == null) {
            urls = requete.imageUrl() == null ? List.of() : List.of(requete.imageUrl());
        }
        evenement.getImages().clear();
        urls.stream()
                .filter(u -> u != null && !u.isBlank())
                .forEach(u -> evenement.getImages().add(new ImageEvenement(evenement, u.trim())));
    }

    public EvenementReponse convertir(Evenement e, Utilisateur utilisateur) {
        return convertir(e, utilisateur, dernierPublie());
    }

    // Seul le dernier événement publié (ou mis en promo) depuis moins de 24 h est "nouveau"
    private Long dernierPublie() {
        LocalDateTime limite = LocalDateTime.now().minusDays(1);
        return evenementRepository.findAll().stream()
                .filter(e -> e.datePublication().isAfter(limite))
                .max(Comparator.comparing(Evenement::datePublication))
                .map(Evenement::getId)
                .orElse(null);
    }

    public long placesPrises(Evenement e, LocalDateTime seance) {
        return inscriptionRepository
                .findByEvenementIdAndStatut(e.getId(), StatutInscription.CONFIRMEE).stream()
                .filter(i -> i.seance().equals(seance))
                .mapToLong(Inscription::personnes)
                .sum();
    }

    private EvenementReponse convertir(Evenement e, Utilisateur utilisateur, Long dernier) {
        boolean inscrit = inscriptionRepository.existsByUtilisateurIdAndEvenementIdAndStatut(
                utilisateur.getId(), e.getId(), StatutInscription.CONFIRMEE);
        List<String> images = e.getImages().stream().map(ImageEvenement::getUrl).toList();
        List<SeanceReponse> seances = e.seances().stream()
                .map(d -> new SeanceReponse(d, Math.max(0, e.getCapacite() - placesPrises(e, d))))
                .toList();
        SeanceReponse prochaine = seances.stream()
                .filter(s -> s.date().isAfter(Horloge.maintenant()))
                .findFirst()
                .orElse(seances.get(seances.size() - 1));
        List<Avis> avis = avisRepository.findByEvenementIdOrderByDateAvisDesc(e.getId());
        return new EvenementReponse(
                e.getId(),
                e.getTitre(),
                e.getDescription(),
                e.getVille() == null ? "" : e.getVille().name(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getCapacite(),
                prochaine.placesRestantes(),
                e.getCategorie().getId(),
                e.getCategorie().getType().name(),
                e.getOrganisateur().getId(),
                e.getOrganisateur().getNomComplet(),
                images.isEmpty() ? null : images.get(0),
                inscrit,
                e.getVille(),
                favoriRepository.existsByUtilisateurIdAndEvenementId(utilisateur.getId(), e.getId()),
                e.getTarifs().stream().map(t -> new TarifDto(t.getLibelle(), t.getPrix())).toList(),
                seances,
                prochaine.date(),
                e.getMaxParCommande(),
                e.getRemise(),
                images,
                avis.stream().mapToInt(Avis::getNote).average().orElse(0),
                avis.size(),
                e.getId().equals(dernier));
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

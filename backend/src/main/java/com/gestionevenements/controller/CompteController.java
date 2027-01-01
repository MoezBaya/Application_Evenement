package com.gestionevenements.controller;

import com.gestionevenements.dto.CompteReponse;
import com.gestionevenements.dto.CompteRequete;
import com.gestionevenements.entity.Utilisateur;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import com.gestionevenements.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** Gestion de tous les comptes, réservée au super administrateur. */
@RestController
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class CompteController {

    private final UtilisateurRepository repository;

    @GetMapping
    public List<CompteReponse> lister() {
        return repository.findAll(Sort.by("nomComplet")).stream()
                .map(u -> new CompteReponse(u.getId(), u.getNomComplet(), u.getEmail(),
                        u.getRole().name(), u.estBloque()))
                .toList();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modifier(@PathVariable("id") Long id,
                         @Valid @RequestBody CompteRequete requete, Principal principal) {
        Utilisateur utilisateur = repository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Utilisateur introuvable"));
        if (utilisateur.getEmail().equals(principal.getName())) {
            throw new RegleMetierException("Vous ne pouvez pas modifier votre propre compte");
        }
        utilisateur.setRole(requete.role());
        utilisateur.setBloque(requete.bloque());
        repository.save(utilisateur);
    }
}

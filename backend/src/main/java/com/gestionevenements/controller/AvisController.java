package com.gestionevenements.controller;

import com.gestionevenements.dto.AvisReponse;
import com.gestionevenements.dto.AvisRequete;
import com.gestionevenements.service.AvisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AvisController {

    private final AvisService avisService;

    @GetMapping("/evenements/{id}/avis")
    public List<AvisReponse> lister(@PathVariable("id") Long id) {
        return avisService.lister(id);
    }

    @PostMapping("/evenements/{id}/avis")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enregistrer(@PathVariable("id") Long id,
                            @Valid @RequestBody AvisRequete requete, Principal principal) {
        avisService.enregistrer(id, requete, principal.getName());
    }

    @DeleteMapping("/avis/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id, Principal principal) {
        avisService.supprimer(id, principal.getName());
    }
}

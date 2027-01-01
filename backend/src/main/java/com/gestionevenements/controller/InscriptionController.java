package com.gestionevenements.controller;

import com.gestionevenements.dto.ReservationRequete;
import com.gestionevenements.dto.ReservationReponse;
import org.springframework.web.bind.annotation.RequestBody;
import com.gestionevenements.dto.ParticipantReponse;
import com.gestionevenements.service.InscriptionService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InscriptionController {

    private final InscriptionService inscriptionService;

    @PostMapping("/evenements/{id}/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public void sinscrire(@PathVariable("id") Long id,
                          @RequestBody(required = false) ReservationRequete requete,
                          Principal principal) {
        inscriptionService.sinscrire(id, requete, principal.getName());
    }

    @DeleteMapping("/evenements/{id}/inscription")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annuler(@PathVariable("id") Long id, Principal principal) {
        inscriptionService.annuler(id, principal.getName());
    }

    @GetMapping("/evenements/{id}/participants")
    @PreAuthorize("hasAnyRole('ORGANISATEUR', 'ADMIN')")
    public List<ParticipantReponse> participants(@PathVariable("id") Long id,
                                                 Principal principal) {
        return inscriptionService.listerParticipants(id, principal.getName());
    }

    @GetMapping("/mes-inscriptions")
    public List<ReservationReponse> mesInscriptions(Principal principal) {
        return inscriptionService.mesInscriptions(principal.getName());
    }
}

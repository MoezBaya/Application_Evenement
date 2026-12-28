package com.gestionevenements.controller;

import com.gestionevenements.dto.EvenementReponse;
import com.gestionevenements.dto.EvenementRequete;
import com.gestionevenements.service.EvenementService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evenements")
@RequiredArgsConstructor
public class EvenementController {

    private final EvenementService evenementService;

    @GetMapping
    public List<EvenementReponse> lister(
            @RequestParam(name = "categorie", required = false) Long categorieId,
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Principal principal) {
        return evenementService.lister(categorieId, date, principal.getName());
    }

    @GetMapping("/{id}")
    public EvenementReponse detail(@PathVariable("id") Long id, Principal principal) {
        return evenementService.detail(id, principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANISATEUR', 'ADMIN')")
    public EvenementReponse creer(@Valid @RequestBody EvenementRequete requete,
                                  Principal principal) {
        return evenementService.creer(requete, principal.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANISATEUR', 'ADMIN')")
    public EvenementReponse modifier(@PathVariable("id") Long id,
                                     @Valid @RequestBody EvenementRequete requete,
                                     Principal principal) {
        return evenementService.modifier(id, requete, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ORGANISATEUR', 'ADMIN')")
    public void supprimer(@PathVariable("id") Long id, Principal principal) {
        evenementService.supprimer(id, principal.getName());
    }
}

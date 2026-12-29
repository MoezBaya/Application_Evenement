package com.gestionevenements.controller;

import com.gestionevenements.service.FavoriService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/evenements/{id}/favori")
@RequiredArgsConstructor
public class FavoriController {
    private final FavoriService favoriService;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ajouter(@PathVariable("id") Long id, Principal principal) {
        favoriService.ajouter(id, principal.getName());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(@PathVariable("id") Long id, Principal principal) {
        favoriService.retirer(id, principal.getName());
    }
}

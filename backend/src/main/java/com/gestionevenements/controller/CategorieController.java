package com.gestionevenements.controller;

import org.springframework.web.bind.annotation.*;
import com.gestionevenements.dto.CategorieReponse;
import com.gestionevenements.dto.CategorieRequete;
import com.gestionevenements.service.CategorieService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategorieController {

    private final CategorieService categorieService;

    @GetMapping
    public List<CategorieReponse> lister() {
        return categorieService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CategorieReponse creer(@Valid @RequestBody CategorieRequete requete) {
        return categorieService.creer(requete);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategorieReponse modifier(@PathVariable("id") Long id,
                                     @Valid @RequestBody CategorieRequete requete) {
        return categorieService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void supprimer(@PathVariable("id") Long id) {
        categorieService.supprimer(id);
    }
}

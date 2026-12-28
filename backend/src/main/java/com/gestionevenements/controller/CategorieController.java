package com.gestionevenements.controller;

import com.gestionevenements.dto.CategorieReponse;
import com.gestionevenements.dto.CategorieRequete;
import com.gestionevenements.service.CategorieService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
}

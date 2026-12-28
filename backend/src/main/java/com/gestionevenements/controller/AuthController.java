package com.gestionevenements.controller;

import com.gestionevenements.dto.ConnexionReponse;
import com.gestionevenements.dto.ConnexionRequete;
import com.gestionevenements.dto.InscriptionCompteRequete;
import com.gestionevenements.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public void inscription(@Valid @RequestBody InscriptionCompteRequete requete) {
        authService.inscrire(requete);
    }

    @PostMapping("/connexion")
    public ConnexionReponse connexion(@Valid @RequestBody ConnexionRequete requete) {
        return authService.connecter(requete);
    }
}

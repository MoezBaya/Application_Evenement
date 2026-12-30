package com.gestionevenements.dto;

import com.gestionevenements.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InscriptionCompteRequete(
        @NotBlank(message = "Le nom complet est obligatoire")
        @Size(max = 100, message = "Le nom complet est trop long")
        String nomComplet,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        @Size(max = 150, message = "L'email est trop long")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
        String motDePasse,
        Role role,
        String codeAdmin) {
}

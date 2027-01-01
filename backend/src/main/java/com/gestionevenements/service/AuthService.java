package com.gestionevenements.service;

import com.gestionevenements.exception.AccesRefuseException;
import com.gestionevenements.dto.ConnexionReponse;
import com.gestionevenements.dto.ConnexionRequete;
import com.gestionevenements.dto.InscriptionCompteRequete;
import com.gestionevenements.entity.Role;
import com.gestionevenements.entity.Utilisateur;
import com.gestionevenements.exception.EmailDejaUtiliseException;
import com.gestionevenements.exception.IdentifiantsInvalidesException;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.repository.UtilisateurRepository;
import com.gestionevenements.security.JwtUtil;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder encodeur;
    private final JwtUtil jwtUtil;
    @Value("${app.admin.code:}")
    private String codeAdmin;

    public void inscrire(InscriptionCompteRequete requete) {
        String email = requete.email().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new EmailDejaUtiliseException();
        }
        if (requete.motDePasse().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegleMetierException("Le mot de passe est trop long");
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setNomComplet(requete.nomComplet().trim());
        utilisateur.setMotDePasseHash(encodeur.encode(requete.motDePasse()));
        utilisateur.setRole(choisirRole(requete));
        utilisateurRepository.save(utilisateur);
    }

    public ConnexionReponse connecter(ConnexionRequete requete) {
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(requete.email().trim().toLowerCase())
                .filter(u -> encodeur.matches(requete.motDePasse(), u.getMotDePasseHash()))
                .orElseThrow(IdentifiantsInvalidesException::new);

        if (utilisateur.estBloque()) {
            throw new AccesRefuseException("Ce compte est bloqué");
        }
        String token = jwtUtil.genererToken(utilisateur.getEmail());
        return new ConnexionReponse(token, utilisateur.getId(), utilisateur.getNomComplet(),
                utilisateur.getEmail(), utilisateur.getRole().name());
    }

    private Role choisirRole(InscriptionCompteRequete requete) {
        if (requete.role() == null) {
            return Role.UTILISATEUR;
        }
        if (requete.role() == Role.ADMIN
                && (codeAdmin.isBlank() || !codeAdmin.equals(requete.codeAdmin()))) {
            throw new RegleMetierException("Code administrateur incorrect");
        }
        if (requete.role() == Role.SUPER_ADMIN) {
            throw new AccesRefuseException("Ce rôle ne peut pas être choisi");
        }
        return requete.role();
    }
}

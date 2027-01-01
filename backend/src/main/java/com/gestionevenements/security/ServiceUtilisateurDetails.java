package com.gestionevenements.security;

import com.gestionevenements.entity.Role;
import com.gestionevenements.entity.Utilisateur;
import com.gestionevenements.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServiceUtilisateurDetails implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public  UserDetails loadUserByUsername(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu"));
        return User
                .withUsername(utilisateur.getEmail())
                .password(utilisateur.getMotDePasseHash())
                .roles(utilisateur.getRole() == Role.SUPER_ADMIN
                        ? new String[]{"SUPER_ADMIN", "ADMIN"}
                        : new String[]{utilisateur.getRole().name()})
                .disabled(utilisateur.estBloque())
                .build();
    }
}

package com.gestionevenements.config;

import com.gestionevenements.entity.Role;
import com.gestionevenements.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Au démarrage : donne le rôle SUPER_ADMIN au compte désigné par SUPER_ADMIN_EMAIL. */
@Component
@RequiredArgsConstructor
public class InitialisationSuperAdmin implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(InitialisationSuperAdmin.class);

    private final UtilisateurRepository repository;
    private final JdbcTemplate jdbc;

    @Value("${app.super-admin.email:}")
    private String email;

    @Override
    public void run(ApplicationArguments args) {
        // L'ancienne colonne peut être un ENUM MySQL qui refuse SUPER_ADMIN
        try {
            jdbc.execute("ALTER TABLE utilisateurs MODIFY role VARCHAR(20) NOT NULL");
        } catch (RuntimeException e) {
            LOG.warn("Colonne role non modifiée : {}", e.getMessage());
        }
        repository.findByEmail(email.trim().toLowerCase()).ifPresent(utilisateur -> {
            utilisateur.setRole(Role.SUPER_ADMIN);
            utilisateur.setBloque(false);
            repository.save(utilisateur);
        });
    }
}

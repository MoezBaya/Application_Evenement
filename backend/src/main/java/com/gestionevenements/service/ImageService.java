package com.gestionevenements.service;

import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

/** Enregistre les images sur le disque du serveur. */
@Service
public class ImageService {

    private static final Pattern NOM_VALIDE = Pattern.compile("[0-9a-f-]{36}\\.(jpg|png)");

    private final Path dossier;

    public ImageService(@Value("${app.images.dossier}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    /** Retourne le chemin relatif de l'image enregistrée. */
    public String enregistrer(MultipartFile fichier) {
        try {
            byte[] contenu = fichier.getBytes();
            String nom = UUID.randomUUID() + "." + extension(contenu);
            Files.createDirectories(dossier);
            Files.write(dossier.resolve(nom), contenu);
            return "/api/images/" + nom;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Path trouver(String nom) {
        Path chemin = dossier.resolve(nom);
        if (!NOM_VALIDE.matcher(nom).matches() || !Files.isRegularFile(chemin)) {
            throw new RessourceNonTrouveeException("Image introuvable");
        }
        return chemin;
    }

    // Vérifie les premiers octets, pas le nom ni le type annoncé par le client
    private String extension(byte[] c) {
        if (c.length > 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8) {
            return "jpg";
        }
        if (c.length > 8 && (c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G') {
            return "png";
        }
        throw new RegleMetierException("Seules les images JPEG ou PNG sont acceptées");
    }
}

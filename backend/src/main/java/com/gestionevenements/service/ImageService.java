package com.gestionevenements.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.gestionevenements.exception.RegleMetierException;
import com.gestionevenements.exception.RessourceNonTrouveeException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@Service
public class ImageService {

    private final Cloudinary cloudinary;

    public ImageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /** Retourne l'URL complète Cloudinary. */
    public String enregistrer(MultipartFile fichier) {
        try {
            byte[] contenu = fichier.getBytes();
            String extension = extension(contenu);
            Map<?, ?> result = cloudinary.uploader().upload(contenu, ObjectUtils.asMap(
                    "folder", "gestion-evenements",
                    "resource_type", "image",
                    "format", extension
            ));
            return result.get("secure_url").toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Ancienne méthode utilisée par ImageController pour servir les images locales.
     * Maintenant que les images sont sur Cloudinary, cette méthode n'est plus nécessaire
     * pour le service d'images, mais si ImageController l'appelle encore, gardez-la
     * avec une implémentation qui lance une exception (ou supprimez l'endpoint).
     */
    public java.nio.file.Path trouver(String nom) {
        throw new RessourceNonTrouveeException("Image introuvable");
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

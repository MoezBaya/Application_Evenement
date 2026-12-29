package com.gestionevenements.controller;

import com.gestionevenements.dto.ImageReponse;
import com.gestionevenements.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANISATEUR', 'ADMIN')")
    public ImageReponse envoyer(@RequestParam("fichier") MultipartFile fichier) {
        return new ImageReponse(imageService.enregistrer(fichier));
    }

    @GetMapping("/{nom}")
    public ResponseEntity<Resource> lire(@PathVariable("nom") String nom) {
        MediaType type = nom.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .body(new FileSystemResource(imageService.trouver(nom)));
    }
}

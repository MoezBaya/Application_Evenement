package com.gestionevenements.exception;

import org.springframework.web.multipart.MaxUploadSizeExceededException;
import com.gestionevenements.dto.ErreurReponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(RessourceNonTrouveeException.class)
    public ResponseEntity<ErreurReponse> nonTrouve(RessourceNonTrouveeException e) {
        return construire(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({EmailDejaUtiliseException.class, RegleMetierException.class})
    public ResponseEntity<ErreurReponse> conflit(RuntimeException e) {
        return construire(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<ErreurReponse> identifiants(IdentifiantsInvalidesException e) {
        return construire(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErreurReponse> accesRefuse(AccesRefuseException e) {
        return construire(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // Levée par @PreAuthorize
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurReponse> roleInsuffisant(AccessDeniedException e) {
        return construire(HttpStatus.FORBIDDEN, "Votre rôle ne permet pas cette action");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> validation(MethodArgumentNotValidException e) {
        Map<String, String> details = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erreur -> details.put(erreur.getField(), erreur.getDefaultMessage()));
        String message = String.join("\n", details.values());
        return ResponseEntity.badRequest().body(new ErreurReponse(400, message, details));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurReponse> requeteIllisible(Exception e) {
        return construire(HttpStatus.BAD_REQUEST, "La requête est mal formée");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> donneesEnConflit(DataIntegrityViolationException e) {
        return construire(HttpStatus.CONFLICT, "Cette donnée existe déjà ou est invalide");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErreurReponse> fichierTropGros(MaxUploadSizeExceededException e) {
        return construire(HttpStatus.CONTENT_TOO_LARGE, "Image trop grande (5 Mo maximum)");
    }

    private ResponseEntity<ErreurReponse> construire(HttpStatus statut, String message) {
        ErreurReponse erreur = new ErreurReponse(statut.value(), message, Map.of());
        return ResponseEntity.status(statut).body(erreur);
    }
}

package com.universite.gestion.controller;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Transforme les erreurs en réponses JSON de la forme {"message": "..."}.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> validation(MethodArgumentNotValidException e) {
        // "nom" en premier pour que le message soit stable quand plusieurs champs sont invalides
        String message = e.getBindingResult().getFieldErrors().stream()
                .sorted((a, b) -> "nom".equals(a.getField()) ? -1 : "nom".equals(b.getField()) ? 1 : 0)
                .map(erreur -> erreur.getDefaultMessage())
                .findFirst()
                .orElse("Requête invalide");
        return Map.of("message", message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> jsonIllisible(HttpMessageNotReadableException e) {
        return Map.of("message", "Corps de requête JSON invalide");
    }

    @ExceptionHandler({EmailDejaUtiliseException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> conflit(RuntimeException e) {
        return Map.of("message", "Cet email est déjà utilisé");
    }

    @ExceptionHandler(EtudiantNonTrouveException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> introuvable(EtudiantNonTrouveException e) {
        return Map.of("message", e.getMessage());
    }
}

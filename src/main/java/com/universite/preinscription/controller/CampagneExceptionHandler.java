package com.universite.preinscription.controller;

import com.universite.preinscription.dto.ApiErrorDTO;
import com.universite.preinscription.exception.CampagneInexistanteException;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

/**
 * Transforme les exceptions métier de B1
 * en réponses HTTP structurées.
 */
@RestControllerAdvice(
        assignableTypes = {
                CampagneController.class,
                CampagneCandidatController.class
        }
)
public class CampagneExceptionHandler {

    // HTTP 404 : campagne introuvable.
    @ExceptionHandler(CampagneInexistanteException.class)
    public ResponseEntity<ApiErrorDTO> campagneInexistante(
            CampagneInexistanteException exception) {

        return construireErreur(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // HTTP 400 : données ou identifiants invalides.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDTO> donneesInvalides(
            IllegalArgumentException exception) {

        return construireErreur(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // HTTP 400 : échec de validation du DTO.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> validationInvalide(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erreur -> erreur.getField()
                        + " : "
                        + erreur.getDefaultMessage())
                .findFirst()
                .orElse("Les données fournies sont invalides.");

        return construireErreur(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // HTTP 400 : échec de validation des paramètres du service.
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDTO> contrainteInvalide(
            ConstraintViolationException exception) {

        return construireErreur(
                HttpStatus.BAD_REQUEST,
                "Les données fournies sont invalides."
        );
    }

    // HTTP 409 : opération incompatible avec le statut actuel.
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorDTO> conflitMetier(
            IllegalStateException exception) {

        return construireErreur(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // HTTP 409 : conflit entre deux transactions concurrentes.
    @ExceptionHandler({
            OptimisticLockingFailureException.class,
            PessimisticLockingFailureException.class
    })
    public ResponseEntity<ApiErrorDTO> conflitConcurrent(
            RuntimeException exception) {

        return construireErreur(
                HttpStatus.CONFLICT,
                "Une opération concurrente a été détectée. Veuillez réessayer."
        );
    }

    // Construit une réponse compatible avec le format d'erreur de A2.
    private ResponseEntity<ApiErrorDTO> construireErreur(
            HttpStatus statut,
            String message) {

        ApiErrorDTO erreur = new ApiErrorDTO(
                Instant.now(),
                statut.value(),
                statut.getReasonPhrase(),
                message
        );

        return ResponseEntity
                .status(statut)
                .body(erreur);
    }
}
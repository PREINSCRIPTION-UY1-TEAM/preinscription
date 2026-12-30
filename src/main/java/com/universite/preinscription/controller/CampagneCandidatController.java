package com.universite.preinscription.controller;

import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.service.CampagneService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST permettant aux candidats
 * de consulter la campagne de préinscription active.
 */
@RestController
@RequestMapping("/candidat/campagnes")
@PreAuthorize("hasRole('CANDIDAT')")
public class CampagneCandidatController {

    // Service chargé de la gestion des campagnes.
    private final CampagneService campagneService;

    // Injection du service par Spring.
    public CampagneCandidatController(
            CampagneService campagneService) {

        this.campagneService = campagneService;
    }

    // Retourne la campagne active ou HTTP 404.
    @GetMapping("/active")
    public ResponseEntity<Campagne> rechercherActive() {

        return campagneService.rechercherCampagneActive()
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }
}
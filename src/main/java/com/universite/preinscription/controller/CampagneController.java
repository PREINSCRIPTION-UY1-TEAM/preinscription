package com.universite.preinscription.controller;

import com.universite.preinscription.dto.CampagneDTO;
import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.service.CampagneService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST administrative de gestion des campagnes.
 * Les données sont échangées au format JSON.
 */
@RestController
@RequestMapping("/admin/campagnes")
@PreAuthorize("hasRole('ADMIN')")
public class CampagneController {

    // Injection du service contenant les règles métier.
    private final CampagneService campagneService;

    public CampagneController(
            CampagneService campagneService) {

        this.campagneService = campagneService;
    }

    // Retourne toutes les campagnes enregistrées.
    @GetMapping
    public List<Campagne> lister() {

        return campagneService.listerCampagnes();
    }

    // Retourne les informations d'une campagne précise.
    @GetMapping("/{id}")
    public Campagne rechercher(@PathVariable Long id) {

        return campagneService.rechercherCampagne(id);
    }

    // Crée une campagne et retourne HTTP 201.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Campagne creer(
            @Valid @RequestBody CampagneDTO dto) {

        return campagneService.creerCampagne(dto);
    }

    // Modifie les informations d'une campagne existante.
    @PostMapping("/{id}/modifier")
    public Campagne modifier(
            @PathVariable Long id,
            @Valid @RequestBody CampagneDTO dto) {

        return campagneService.modifierCampagne(id, dto);
    }

    // Ouvre une campagne après vérification des règles métier.
    @PostMapping("/{id}/ouvrir")
    public Campagne ouvrir(@PathVariable Long id) {

        return campagneService.ouvrirCampagne(id);
    }

    // Ferme définitivement une campagne ouverte.
    @PostMapping("/{id}/fermer")
    public Campagne fermer(@PathVariable Long id) {

        return campagneService.fermerCampagne(id);
    }
}
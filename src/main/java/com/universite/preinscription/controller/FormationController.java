package com.universite.preinscription.controller;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.service.FormationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService formationService;

    public FormationController(FormationService formationService) {
        this.formationService = formationService;
    }

    // Ajouter une formation
    @PostMapping
    public ResponseEntity<FormationDTO> ajouterFormation(
            @Valid @RequestBody FormationDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(formationService.ajouterFormation(dto));
    }

    // Consulter les formations actives
    @GetMapping
    public ResponseEntity<List<FormationDTO>> obtenirFormationsActives() {

        return ResponseEntity.ok(
            formationService.obtenirFormationsActives()
        );
    }

    // Consulter toutes les formations : administrateur uniquement
    @GetMapping("/toutes")
    public ResponseEntity<List<FormationDTO>> obtenirToutesLesFormations() {

        return ResponseEntity.ok(
            formationService.obtenirToutesLesFormations()
        );
    }

    // Consulter une formation par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<FormationDTO> obtenirFormationParId(
            @PathVariable Long id,
            Authentication authentication) {

        boolean estAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN")
                );

        FormationDTO formation = estAdmin
                ? formationService.obtenirFormationParId(id)
                : formationService.obtenirFormationActiveParId(id);

        return ResponseEntity.ok(formation);
    }

    // Modifier une formation
    @PutMapping("/{id}")
    public ResponseEntity<FormationDTO> modifierFormation(
            @PathVariable Long id,
            @Valid @RequestBody FormationDTO dto) {

        return ResponseEntity.ok(
            formationService.modifierFormation(id, dto)
        );
    }

    // Désactiver une formation
    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<FormationDTO> desactiverFormation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            formationService.desactiverFormation(id)
        );
    }

    // Réactiver une formation
    @PatchMapping("/{id}/reactiver")
    public ResponseEntity<FormationDTO> reactiverFormation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            formationService.reactiverFormation(id)
        );
    }
}
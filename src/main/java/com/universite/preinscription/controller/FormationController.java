package com.universite.preinscription.controller;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.service.FormationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService formationService;
    public FormationController(FormationService formationService) {
        this.formationService = formationService;
    }

    @PostMapping
    public ResponseEntity<FormationDTO> ajouterFormation(@Valid @RequestBody FormationDTO dto) {
        FormationDTO nouvelleFormation = formationService.ajouterFormation(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nouvelleFormation);
    }

    @GetMapping
    public ResponseEntity<List<FormationDTO>> obtenirFormationsActives() {
        List<FormationDTO> formations = formationService.obtenirFormationsActives();
        return ResponseEntity.ok(formations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormationDTO> obtenirFormationParId(@PathVariable Long id) {
        FormationDTO formation = formationService.obtenirFormationParId(id);
        return ResponseEntity.ok(formation);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FormationDTO> modifierFormation(@PathVariable Long id, @Valid @RequestBody FormationDTO dto) {
        FormationDTO formationModifiee =
                formationService.modifierFormation(id, dto);
        return ResponseEntity.ok(formationModifiee);
    }

    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<FormationDTO> desactiverFormation(@PathVariable Long id) {
        FormationDTO formationDesactivee = formationService.desactiverFormation(id);
        return ResponseEntity.ok(formationDesactivee);
    }
}
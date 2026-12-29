package com.universite.preinscription.controller;

import com.universite.preinscription.dto.DossierDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.exception.DossierIntrouvableException;
import com.universite.preinscription.service.DossierPreinscriptionService;
import com.universite.preinscription.service.UtilisateurService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/candidat/dossiers")
public class DossierPreinscriptionController {

    private final DossierPreinscriptionService dossierService;
    private final UtilisateurService utilisateurService;

    public DossierPreinscriptionController(
            DossierPreinscriptionService dossierService,
            UtilisateurService utilisateurService) {

        this.dossierService = dossierService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public List<DossierDTO> lister(Principal principal) {

        return dossierService.listerDossiersCandidat(
                candidatId(principal)
        );
    }

    @GetMapping("/{id}")
    public DossierDTO consulter(
            @PathVariable("id") Long id,
            Principal principal) {

        return dossierService.rechercherDossierCandidat(
                id,
                candidatId(principal)
        );
    }

    private Long candidatId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentification requise."
            );
        }

        Utilisateur utilisateur = utilisateurService
                .rechercherParEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilisateur introuvable."
                ));

        if (!utilisateur.isActif()
                || utilisateur.getRole() != Role.CANDIDAT) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès non autorisé."
            );
        }

        return utilisateur.getId();
    }

    @ExceptionHandler(DossierIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public org.springframework.http.ProblemDetail gererDossierIntrouvable(
            DossierIntrouvableException exception) {

        return org.springframework.http.ProblemDetail
                .forStatusAndDetail(
                        HttpStatus.NOT_FOUND,
                        exception.getMessage()
                );
    }
}
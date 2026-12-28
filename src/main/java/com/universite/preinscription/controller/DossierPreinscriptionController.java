package com.universite.preinscription.controller;

import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.service.DossierPreinscriptionService;
import com.universite.preinscription.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;

@Controller
@RequestMapping("/candidat/dossiers")
public class DossierPreinscriptionController {

    private final DossierPreinscriptionService dossierService;
    private final UtilisateurService utilisateurService;

    public DossierPreinscriptionController(DossierPreinscriptionService dossierService,
                                           UtilisateurService utilisateurService) {
        this.dossierService = dossierService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String lister(Principal principal, Model model) {
        model.addAttribute("dossiers",
                dossierService.listerDossiersCandidat(candidatId(principal)));
        return "candidat/dossiers";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable("id") Long id, Principal principal, Model model) {
        try {
            model.addAttribute("dossier",
                    dossierService.rechercherDossierCandidat(id, candidatId(principal)));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "candidat/dossier";
    }

    private Long candidatId(Principal principal) {
        return utilisateurService.rechercherParEmail(principal.getName())
                .map(Utilisateur::getId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}

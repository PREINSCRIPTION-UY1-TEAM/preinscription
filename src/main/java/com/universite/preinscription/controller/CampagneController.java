package com.universite.preinscription.controller;

import com.universite.preinscription.dto.CampagneDTO;
import com.universite.preinscription.service.CampagneService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Contrôleur Spring MVC des actions administratives sur les campagnes.
 * Toutes les routes commencent par /admin/campagnes et sont réservées à ADMIN.
 */
@Controller
@RequestMapping("/admin/campagnes")
@PreAuthorize("hasRole('ADMIN')")
public class CampagneController {

    // Service contenant les règles métier ; le contrôleur ne manipule pas JPA directement.
    private final CampagneService campagneService;

    public CampagneController(CampagneService campagneService) {
        this.campagneService = campagneService;
    }

    // GET : affiche la liste et initialise un formulaire vide.
    @GetMapping
    public String lister(Model model) {
        model.addAttribute("campagnes", campagneService.listerCampagnes());
        model.addAttribute("campagneDTO", new CampagneDTO());
        return "admin/campagnes";
    }

    // POST : valide puis crée une nouvelle campagne ou réaffiche les erreurs.
    @PostMapping
    public String creer(@Valid CampagneDTO campagneDTO,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("campagnes", campagneService.listerCampagnes());
            return "admin/campagnes";
        }

        try {
            campagneService.creerCampagne(campagneDTO);
            redirectAttributes.addFlashAttribute("success", "Campagne créée avec succès.");
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("periode.invalide", exception.getMessage());
            model.addAttribute("campagnes", campagneService.listerCampagnes());
            return "admin/campagnes";
        }

        return "redirect:/admin/campagnes";
    }

    // POST : modifier une campagne existante grâce à son identifiant dans l'URL.
    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid CampagneDTO campagneDTO,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("campagnes", campagneService.listerCampagnes());
            return "admin/campagnes";
        }

        try {
            campagneService.modifierCampagne(id, campagneDTO);
            redirectAttributes.addFlashAttribute("success", "Campagne modifiée avec succès.");
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("periode.invalide", exception.getMessage());
            model.addAttribute("campagnes", campagneService.listerCampagnes());
            return "admin/campagnes";
        }

        return "redirect:/admin/campagnes";
    }

    // POST : ouvre la campagne sélectionnée.
    @PostMapping("/{id}/ouvrir")
    public String ouvrir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        campagneService.ouvrirCampagne(id);
        redirectAttributes.addFlashAttribute("success", "Campagne ouverte avec succès.");
        return "redirect:/admin/campagnes";
    }

    // POST : ferme la campagne sélectionnée.
    @PostMapping("/{id}/fermer")
    public String fermer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        campagneService.fermerCampagne(id);
        redirectAttributes.addFlashAttribute("success", "Campagne fermée avec succès.");
        return "redirect:/admin/campagnes";
    }
}

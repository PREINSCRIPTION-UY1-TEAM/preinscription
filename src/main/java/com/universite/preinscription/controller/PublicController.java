
package com.universite.preinscription.controller;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.service.CampagneService;
import com.universite.preinscription.service.FormationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Controller
public class PublicController {

    private final CampagneService campagneService;
    private final FormationService formationService;

    // Injection des services métier B1 et B2.
    public PublicController(
            CampagneService campagneService,
            FormationService formationService) {

        this.campagneService = campagneService;
        this.formationService = formationService;
    }

    // ==================== ACCUEIL ====================

    /**
     * Affiche la campagne active et un aperçu
     * des formations disponibles.
     */
    @GetMapping("/")
    public String accueil(Model model) {

        // B1 : récupération de la campagne actuellement ouverte.
        var campagneActive =
                campagneService.rechercherCampagneActive();

        model.addAttribute(
                "campagneActive",
                campagneActive.orElse(null)
        );

        model.addAttribute(
                "campagneOuverte",
                campagneActive.isPresent()
        );

        // B2 : récupération des formations actives.
        List<FormationDTO> formations =
                recupererFormationsActives();

        model.addAttribute(
                "nombreFormations",
                formations.size()
        );

        // Limite l'aperçu à cinq formations sur l'accueil.
        model.addAttribute(
                "formationsApercu",
                formations.stream()
                        .limit(5)
                        .toList()
        );

        return "public/accueil";
    }

    // ==================== A PROPOS ====================

    /**
     * Présentation du projet pédagogique.
     */
    @GetMapping("/a-propos")
    public String aPropos() {

        return "public/a-propos";
    }

    // ==================== FORMATIONS ==================

    /**
     * Affiche le catalogue des formations actives.
     * Permet la recherche et le filtrage par niveau.
     */
    @GetMapping("/formations")
    public String formations(
            @RequestParam(name = "recherche",
                    defaultValue = "") String recherche,

            @RequestParam(name = "niveau",
                    defaultValue = "") String niveau,

            Model model) {

        recherche = recherche.strip();
        niveau = niveau.strip();

        // Récupère uniquement les formations actives.
        List<FormationDTO> formationsActives =
                recupererFormationsActives();

        // Extrait les niveaux disponibles sans doublons.
        List<String> niveaux =
                formationsActives.stream()
                        .map(FormationDTO::getNiveau)
                        .distinct()
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .toList();

        // Normalise les critères pour faciliter la recherche.
        String rechercheNormalisee =
                normaliserTexte(recherche);

        String niveauNormalise =
                normaliserTexte(niveau);

        // Applique simultanément la recherche et le filtre.
        List<FormationDTO> formationsFiltrees =
                formationsActives.stream()

                        .filter(formation ->
                                correspondRecherche(
                                        formation,
                                        rechercheNormalisee
                                )
                        )

                        .filter(formation ->
                                niveauNormalise.isEmpty()
                                        || normaliserTexte(
                                                formation.getNiveau()
                                        ).equals(niveauNormalise)
                        )

                        .toList();

        // Transmet les données au template Thymeleaf.
        model.addAttribute(
                "formations",
                formationsFiltrees
        );

        model.addAttribute(
                "niveaux",
                niveaux
        );

        model.addAttribute(
                "recherche",
                recherche
        );

        model.addAttribute(
                "niveauSelectionne",
                niveau
        );

        model.addAttribute(
                "nombreFormations",
                formationsActives.size()
        );

        model.addAttribute(
                "nombreResultats",
                formationsFiltrees.size()
        );

        model.addAttribute(
                "filtresActifs",
                !recherche.isEmpty() || !niveau.isEmpty()
        );

        return "public/formations";
    }

    // ==================== CONDITIONS ==================

    /**
     * Présente les démarches de préinscription.
     */
    @GetMapping("/conditions")
    public String conditions() {

        return "public/conditions";
    }

    // ==================== FAQ =========================

    /**
     * Affiche les questions fréquentes.
     */
    @GetMapping("/faq")
    public String faq() {

        return "public/faq";
    }

    // ================= METHODES INTERNES ==============

    /**
     * Récupère les formations actives et les trie
     * par nom, niveau puis code.
     */
    private List<FormationDTO> recupererFormationsActives() {

        return formationService
                .obtenirFormationsActives()
                .stream()

                .sorted(
                        Comparator.comparing(
                                (FormationDTO formation) ->
                                        normaliserTexte(
                                                formation.getNom()
                                        )
                        )
                        .thenComparing(formation ->
                                normaliserTexte(
                                        formation.getNiveau()
                                )
                        )
                        .thenComparing(FormationDTO::getCode)
                )

                .toList();
    }

    /**
     * Vérifie si le nom ou le code d'une formation
     * correspond au texte recherché.
     */
    private boolean correspondRecherche(
            FormationDTO formation,
            String recherche) {

        if (recherche.isEmpty()) {

            return true;
        }

        return normaliserTexte(formation.getNom())
                .contains(recherche)

                || normaliserTexte(formation.getCode())
                .contains(recherche);
    }

    /**
     * Ignore les accents, les majuscules
     * et les espaces inutiles lors des recherches.
     */
    private String normaliserTexte(String texte) {

        if (texte == null) {

            return "";
        }

        return Normalizer
                .normalize(
                        texte.strip(),
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
    }
}

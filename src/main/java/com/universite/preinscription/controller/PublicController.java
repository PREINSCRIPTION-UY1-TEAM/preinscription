package com.universite.preinscription.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicController {

    /**
     * Page d'accueil publique.
     */
    @GetMapping("/")
    public String accueil() {
        return "public/accueil";
    }

    /**
     * Présentation du projet.
     */
    @GetMapping("/a-propos")
    public String aPropos() {
        return "public/a-propos";
    }

    /**
     * Informations sur les formations.
     */
    @GetMapping("/formations")
    public String formations() {
        return "public/formations";
    }

    /**
     * Conditions de préinscription.
     */
    @GetMapping("/conditions")
    public String conditions() {
        return "public/conditions";
    }

    /**
     * Questions fréquentes.
     */
    @GetMapping("/faq")
    public String faq() {
        return "public/faq";
    }
}
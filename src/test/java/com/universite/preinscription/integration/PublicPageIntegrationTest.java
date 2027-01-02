
package com.universite.preinscription.integration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests d'intégration des interfaces publiques.
 *
 * Vérifie le fonctionnement des contrôleurs,
 * des templates Thymeleaf et de Spring Security.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PublicPageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ==========================================
    // 1. PAGES PUBLIQUES
    // ==========================================

    @Test
    void doitAfficherLaPageAccueilSansAuthentification()
            throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/accueil"))
                .andExpect(content().string(
                        containsString("Préinscription")
                ));
    }

    @Test
    void doitAfficherLaPageAPropos()
            throws Exception {

        mockMvc.perform(get("/a-propos"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/a-propos"));
    }

    @Test
    void doitAfficherLaPageFormations()
            throws Exception {

        mockMvc.perform(get("/formations"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/formations"));
    }

    @Test
    void doitAfficherLaPageConditions()
            throws Exception {

        mockMvc.perform(get("/conditions"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/conditions"));
    }

    @Test
    void doitAfficherLaPageFAQ()
            throws Exception {

        mockMvc.perform(get("/faq"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/faq"));
    }

    // ==========================================
    // 2. PAGES D'AUTHENTIFICATION
    // ==========================================

    @Test
    void doitAfficherLeFormulaireInscription()
            throws Exception {

        // Vérifie également la présence du DTO
        // nécessaire au formulaire Thymeleaf.
        mockMvc.perform(get("/inscription"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/inscription"))
                .andExpect(model().attributeExists(
                        "inscriptionDTO"
                ));
    }

    @Test
    void doitAfficherLeFormulaireConnexion()
            throws Exception {

        mockMvc.perform(get("/connexion"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/connexion"));
    }

    // ==========================================
    // 3. RESSOURCES STATIQUES
    // ==========================================

    @Test
    void doitAutoriserLaFeuilleCSSPublique()
            throws Exception {

        mockMvc.perform(get("/css/public.css"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith("text/css"));
    }

    @Test
    void doitAutoriserLaFeuilleCSSAuthentification()
            throws Exception {

        mockMvc.perform(get("/css/auth.css"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith("text/css"));
    }

    // ==========================================
    // 4. PROTECTION DES ESPACES PRIVES
    // ==========================================

    @Test
    void doitProtegerEspaceAdministrateur()
            throws Exception {

        // Un visiteur non connecté ne doit pas
        // accéder aux campagnes administratives.
        mockMvc.perform(get("/admin/campagnes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void doitProtegerEspaceCandidat()
            throws Exception {

        mockMvc.perform(get("/candidat/campagnes/active"))
                .andExpect(status().isUnauthorized());
    }

    // ==========================================
    // 5. PROTECTION CSRF DES FORMULAIRES
    // ==========================================

    @Test
    void doitInclureUnJetonCsrfDansInscription()
            throws Exception {

        // Vérifie le HTML réellement généré
        // par le moteur de templates Thymeleaf.
        mockMvc.perform(get("/inscription"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("name=\"_csrf\"")
                ));
    }

    @Test
    void doitInclureUnJetonCsrfDansConnexion()
            throws Exception {

        mockMvc.perform(get("/connexion"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("name=\"_csrf\"")
                ));
    }
}

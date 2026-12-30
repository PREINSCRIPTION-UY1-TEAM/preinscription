package com.universite.preinscription.integration;

import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.repository.FormationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration de la gestion des formations.
 *
 * Vérifie les routes HTTP, les autorisations,
 * les règles métier et la persistance dans H2.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Responsable : B2 - Gestion des formations
 */
@SpringBootTest
@AutoConfigureMockMvc
class FormationApiIntegrationTest {

    private static final String URL = "/api/formations";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormationRepository formationRepository;

    private Formation formationActive;
    private Formation formationInactive;

    // =====================================================
    // INITIALISATION
    // =====================================================

    @BeforeEach
    void initialiser() {

        formationRepository.deleteAll();

        formationActive = creerFormation(
            "INFO-L1", "Informatique", true
        );

        formationInactive = creerFormation(
            "MATH-L1", "Mathématiques", false
        );
    }

    // =====================================================
    // TESTS DE SECURITE
    // =====================================================

    // TEST 1 : Visiteur non authentifié

    @Test
    void refuserVisiteurNonConnecte() throws Exception {

        mockMvc.perform(get(URL))
            .andExpect(status().isUnauthorized());
    }

    // TEST 2 : Consultation par un candidat

    @Test
    void candidatConsulteFormationsActives() throws Exception {

        mockMvc.perform(get(URL)
                .with(user("candidat").roles("CANDIDAT")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].code").value("INFO-L1"))
            .andExpect(jsonPath("$[0].actif").value(true));
    }

    // TEST 3 : Création interdite au candidat

    @Test
    void candidatNePeutPasCreerFormation() throws Exception {

        mockMvc.perform(post(URL)
                .with(user("candidat").roles("CANDIDAT"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation("PHY-L1", "Physique")))
            .andExpect(status().isForbidden());

        assertFalse(
            formationRepository.existsByCode("PHY-L1")
        );
    }

    // TEST 4 : Modification interdite au candidat

    @Test
    void candidatNePeutPasModifierFormation() throws Exception {

        mockMvc.perform(put(URL + "/{id}", formationActive.getId())
                .with(user("candidat").roles("CANDIDAT"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation("INFO-L1", "Nom modifié")))
            .andExpect(status().isForbidden());

        assertEquals(
            "Informatique",
            formationRepository.findById(
                formationActive.getId()
            ).orElseThrow().getNom()
        );
    }

    // TEST 5 : Désactivation interdite au candidat

    @Test
    void candidatNePeutPasDesactiverFormation() throws Exception {

        mockMvc.perform(patch(
                URL + "/{id}/desactiver",
                formationActive.getId())
                .with(user("candidat").roles("CANDIDAT"))
                .with(csrf()))
            .andExpect(status().isForbidden());

        assertTrue(
            formationRepository.findById(
                formationActive.getId()
            ).orElseThrow().isActif()
        );
    }

    // TEST 6 : Réactivation interdite au candidat

    @Test
    void candidatNePeutPasReactiverFormation() throws Exception {

        mockMvc.perform(patch(
                URL + "/{id}/reactiver",
                formationInactive.getId())
                .with(user("candidat").roles("CANDIDAT"))
                .with(csrf()))
            .andExpect(status().isForbidden());

        assertFalse(
            formationRepository.findById(
                formationInactive.getId()
            ).orElseThrow().isActif()
        );
    }

    // TEST 7 : Liste administrative interdite au candidat

    @Test
    void candidatNePeutPasConsulterToutesFormations()
            throws Exception {

        mockMvc.perform(get(URL + "/toutes")
                .with(user("candidat").roles("CANDIDAT")))
            .andExpect(status().isForbidden());
    }

    // =====================================================
    // TESTS DES FONCTIONNALITES ADMINISTRATEUR
    // =====================================================

    // TEST 8 : Création d'une formation

    @Test
    void administrateurCreeFormation() throws Exception {

        mockMvc.perform(post(URL)
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation("phy-l1", "Physique")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.code").value("PHY-L1"))
            .andExpect(jsonPath("$.nom").value("Physique"))
            .andExpect(jsonPath("$.actif").value(true));

        assertTrue(
            formationRepository.existsByCode("PHY-L1")
        );
    }

    // TEST 9 : Modification d'une formation

    @Test
    void administrateurModifieFormation() throws Exception {

        mockMvc.perform(put(URL + "/{id}", formationActive.getId())
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation(
                    "INFO-L1", "Informatique générale"
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nom")
                .value("Informatique générale"));

        assertEquals(
            "Informatique générale",
            formationRepository.findById(
                formationActive.getId()
            ).orElseThrow().getNom()
        );
    }

    // TEST 10 : Désactivation

    @Test
    void administrateurDesactiveFormation() throws Exception {

        mockMvc.perform(patch(
                URL + "/{id}/desactiver",
                formationActive.getId())
                .with(user("admin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.actif").value(false));

        assertFalse(
            formationRepository.findById(
                formationActive.getId()
            ).orElseThrow().isActif()
        );
    }

    // TEST 11 : Réactivation

    @Test
    void administrateurReactiveFormation() throws Exception {

        mockMvc.perform(patch(
                URL + "/{id}/reactiver",
                formationInactive.getId())
                .with(user("admin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.actif").value(true));

        assertTrue(
            formationRepository.findById(
                formationInactive.getId()
            ).orElseThrow().isActif()
        );
    }

    // TEST 12 : Consultation de toutes les formations

    @Test
    void administrateurConsulteToutesFormations()
            throws Exception {

        mockMvc.perform(get(URL + "/toutes")
                .with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    // =====================================================
    // TESTS DES ERREURS ET VALIDATIONS
    // =====================================================

    // TEST 13 : Code déjà utilisé

    @Test
    void refuserCodeDejaUtilise() throws Exception {

        mockMvc.perform(post(URL)
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation("info-l1", "Autre formation")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.statut").value(409));

        assertEquals(2, formationRepository.count());
    }

    // TEST 14 : Formation inexistante

    @Test
    void retourner404PourFormationInexistante()
            throws Exception {

        mockMvc.perform(get(URL + "/{id}", Long.MAX_VALUE)
                .with(user("admin").roles("ADMIN")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.statut").value(404));
    }

    // TEST 15 : Formation inactive invisible au candidat

    @Test
    void candidatNePeutPasConsulterFormationInactive()
            throws Exception {

        mockMvc.perform(get(
                URL + "/{id}", formationInactive.getId())
                .with(user("candidat").roles("CANDIDAT")))
            .andExpect(status().isNotFound());
    }

    // TEST 16 : Données invalides

    @Test
    void refuserDonneesInvalides() throws Exception {

        mockMvc.perform(post(URL)
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "code": "CODE INVALIDE!",
                        "nom": "",
                        "niveau": ""
                    }
                    """))
            .andExpect(status().isBadRequest());

        assertEquals(2, formationRepository.count());
    }

    // TEST 17 : Protection CSRF

    @Test
    void refuserCreationSansCsrf() throws Exception {

        mockMvc.perform(post(URL)
                .with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonFormation("PHY-L1", "Physique")))
            .andExpect(status().isForbidden());

        assertFalse(
            formationRepository.existsByCode("PHY-L1")
        );
    }

    // TEST 18 : Consultation inactive par un administrateur

    @Test
    void administrateurConsulteFormationInactive()
            throws Exception {

        mockMvc.perform(get(
                URL + "/{id}", formationInactive.getId())
                .with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("MATH-L1"))
            .andExpect(jsonPath("$.actif").value(false));
    }

    // =====================================================
    // METHODES UTILITAIRES
    // =====================================================

    private Formation creerFormation(
            String code,
            String nom,
            boolean actif) {

        Formation formation = new Formation();

        formation.setCode(code);
        formation.setNom(nom);
        formation.setNiveau("Licence 1");
        formation.setActif(actif);

        return formationRepository.saveAndFlush(formation);
    }

    private String jsonFormation(String code, String nom) {

        return """
            {
                "code": "%s",
                "nom": "%s",
                "niveau": "Licence 1"
            }
            """.formatted(code, nom);
    }
}
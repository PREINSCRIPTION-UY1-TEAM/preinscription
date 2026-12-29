package com.universite.preinscription.integration;

import com.universite.preinscription.dto.CampagneDTO;
import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;
import com.universite.preinscription.repository.CampagneRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration HTTP du module B1.
 * Vérifie les routes, les autorisations, les validations
 * et la persistance réelle des campagnes dans H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CampagneApiIntegrationTest {

    private static final String ADMIN_URL = "/admin/campagnes";

    private static final String CANDIDAT_URL =
            "/candidat/campagnes/active";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CampagneRepository campagneRepository;

    private LocalDate aujourdHui;
    private CampagneDTO dto;

    // Prépare un environnement de test isolé.
    @BeforeEach
    void initialiser() {

        campagneRepository.deleteAll();
        campagneRepository.flush();

        aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Douala")
        );

        dto = new CampagneDTO();

        dto.setLibelle("Préinscription Sciences");
        dto.setAnneeAcademique("2026-2027");
        dto.setDateDebut(aujourdHui.minusDays(1));
        dto.setDateFin(aujourdHui.plusDays(30));
    }

    // ==================== SECURITE ====================

    // Test 1 : un visiteur ne peut pas accéder à l'administration.
    @Test
    void visiteurNePeutPasListerCampagnes() throws Exception {

        mockMvc.perform(get(ADMIN_URL))
                .andExpect(status().isUnauthorized());
    }

    // Test 2 : un candidat ne possède pas les droits administratifs.
    @Test
    void candidatNePeutPasListerCampagnesAdmin() throws Exception {

        mockMvc.perform(get(ADMIN_URL)
                        .with(user("candidat").roles("CANDIDAT")))
                .andExpect(status().isForbidden());
    }

    // Test 3 : un administrateur peut consulter les campagnes.
    @Test
    void adminPeutListerCampagnes() throws Exception {

        creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(get(ADMIN_URL)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].statut").value("BROUILLON"));
    }

    // ==================== CREATION ====================

    // Test 4 : création et enregistrement réel d'une campagne.
    @Test
    void adminPeutCreerCampagne() throws Exception {

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.libelle").value(dto.getLibelle()))
                .andExpect(jsonPath("$.anneeAcademique").value("2026-2027"))
                .andExpect(jsonPath("$.statut").value("BROUILLON"));

        campagneRepository.flush();

        assertEquals(1L, campagneRepository.count());

        assertEquals(
                StatutCampagne.BROUILLON,
                campagneRepository.findAll().get(0).getStatut()
        );
    }

    // Test 5 : un candidat ne peut pas créer de campagne.
    @Test
    void candidatNePeutPasCreerCampagne() throws Exception {

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("candidat").roles("CANDIDAT"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        assertEquals(0L, campagneRepository.count());
    }

    // Test 6 : une requête POST sans protection CSRF est refusée.
    @Test
    void creationSansCsrfEstRefusee() throws Exception {

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        assertEquals(0L, campagneRepository.count());
    }

    // =================== VALIDATION ===================

    // Test 7 : refus d'un libellé vide.
    @Test
    void refuseLibelleVide() throws Exception {

        dto.setLibelle(" ");

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());

        assertEquals(0L, campagneRepository.count());
    }

    // Test 8 : refus d'une année académique mal formatée.
    @Test
    void refuseFormatAnneeInvalide() throws Exception {

        dto.setAnneeAcademique("2026/2027");

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        assertEquals(0L, campagneRepository.count());
    }

    // Test 9 : les années académiques doivent être consécutives.
    @Test
    void refuseAnneesNonConsecutives() throws Exception {

        dto.setAnneeAcademique("2026-2030");

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));

        assertEquals(0L, campagneRepository.count());
    }

    // Test 10 : la date de début doit précéder la date de fin.
    @Test
    void refusePeriodeIncoherente() throws Exception {

        dto.setDateDebut(aujourdHui.plusDays(20));
        dto.setDateFin(aujourdHui.plusDays(5));

        mockMvc.perform(post(ADMIN_URL)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        assertEquals(0L, campagneRepository.count());
    }

    // ================= CONSULTATION ===================

    // Test 11 : consultation d'une campagne existante.
    @Test
    void adminPeutConsulterCampagne() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(get(ADMIN_URL + "/{id}", campagne.getId())
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(campagne.getId()))
                .andExpect(jsonPath("$.libelle").value(campagne.getLibelle()));
    }

    // Test 12 : une campagne inexistante retourne HTTP 404.
    @Test
    void campagneInexistanteRetourne404() throws Exception {

        mockMvc.perform(get(ADMIN_URL + "/{id}", Long.MAX_VALUE)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // ================== MODIFICATION ==================

    // Test 13 : modification et persistance du nouveau libellé.
    @Test
    void adminPeutModifierCampagne() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.BROUILLON);

        dto.setLibelle("Nouvelle campagne Sciences");

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/modifier", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelle").value(dto.getLibelle()))
                .andExpect(jsonPath("$.statut").value("BROUILLON"));

        campagneRepository.flush();

        assertEquals(
                dto.getLibelle(),
                campagneRepository.findById(campagne.getId())
                        .orElseThrow()
                        .getLibelle()
        );
    }

    // =================== OUVERTURE ====================

    // Test 14 : ouverture d'une campagne valide.
    @Test
    void adminPeutOuvrirCampagne() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/ouvrir", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OUVERTE"));

        campagneRepository.flush();

        assertEquals(
                1L,
                campagneRepository.countByStatut(StatutCampagne.OUVERTE)
        );
    }

    // Test 15 : une campagne expirée ne peut pas être ouverte.
    @Test
    void refuseOuvertureCampagneExpiree() throws Exception {

        Campagne campagne = creerCampagne(
                StatutCampagne.BROUILLON,
                aujourdHui.minusDays(30),
                aujourdHui.minusDays(1)
        );

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/ouvrir", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));

        assertEquals(
                StatutCampagne.BROUILLON,
                campagneRepository.findById(campagne.getId())
                        .orElseThrow()
                        .getStatut()
        );
    }

    // Test 16 : refus d'ouverture avant la date de début.
    @Test
    void refuseOuvertureCampagneFuture() throws Exception {

        Campagne campagne = creerCampagne(
                StatutCampagne.BROUILLON,
                aujourdHui.plusDays(5),
                aujourdHui.plusDays(30)
        );

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/ouvrir", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isConflict());
    }

    // =================== FERMETURE ====================

    // Test 17 : fermeture définitive d'une campagne ouverte.
    @Test
    void adminPeutFermerCampagne() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.OUVERTE);

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/fermer", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("FERMEE"));

        campagneRepository.flush();

        assertEquals(
                0L,
                campagneRepository.countByStatut(StatutCampagne.OUVERTE)
        );
    }

    // Test 18 : une campagne fermée ne peut pas être rouverte.
    @Test
    void refuseReouvertureCampagneFermee() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.FERMEE);

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/ouvrir", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isConflict());
    }

    // Test 19 : une campagne fermée ne peut plus être modifiée.
    @Test
    void refuseModificationCampagneFermee() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.FERMEE);

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/modifier", campagne.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    // ================= ACCES CANDIDAT =================

    // Test 20 : le candidat peut consulter la campagne active.
    @Test
    void candidatPeutConsulterCampagneActive() throws Exception {

        Campagne campagne =
                creerCampagne(StatutCampagne.OUVERTE);

        creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(get(CANDIDAT_URL)
                        .with(user("candidat").roles("CANDIDAT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(campagne.getId()))
                .andExpect(jsonPath("$.statut").value("OUVERTE"));
    }

    // Test 21 : aucune campagne active si la période est expirée.
    @Test
    void absenceCampagneActiveRetourne404() throws Exception {

        creerCampagne(
                StatutCampagne.OUVERTE,
                aujourdHui.minusDays(30),
                aujourdHui.minusDays(1)
        );

        creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(get(CANDIDAT_URL)
                        .with(user("candidat").roles("CANDIDAT")))
                .andExpect(status().isNotFound());
    }

    // ================= UNICITE METIER =================

    // Test 22 : ouvrir une nouvelle campagne ferme l'ancienne.
    @Test
    void ouvertureNouvelleCampagneFermeAncienne() throws Exception {

        Campagne ancienne =
                creerCampagne(StatutCampagne.OUVERTE);

        Campagne nouvelle =
                creerCampagne(StatutCampagne.BROUILLON);

        mockMvc.perform(post(
                        ADMIN_URL + "/{id}/ouvrir", nouvelle.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OUVERTE"));

        campagneRepository.flush();

        assertEquals(
                StatutCampagne.FERMEE,
                campagneRepository.findById(ancienne.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(nouvelle.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                1L,
                campagneRepository.countByStatut(StatutCampagne.OUVERTE)
        );
    }

    // ================= DONNEES DE TEST ================

    // Crée une campagne dont la période inclut aujourd'hui.
    private Campagne creerCampagne(StatutCampagne statut) {

        return creerCampagne(
                statut,
                aujourdHui.minusDays(1),
                aujourdHui.plusDays(30)
        );
    }

    // Enregistre une campagne avec une période personnalisée.
    private Campagne creerCampagne(
            StatutCampagne statut,
            LocalDate dateDebut,
            LocalDate dateFin) {

        Campagne campagne = new Campagne();

        campagne.setLibelle("Campagne de test");
        campagne.setAnneeAcademique("2026-2027");
        campagne.setDateDebut(dateDebut);
        campagne.setDateFin(dateFin);
        campagne.setStatut(statut);

        return campagneRepository.saveAndFlush(campagne);
    }
}
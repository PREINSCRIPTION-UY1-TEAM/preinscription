package com.universite.preinscription.integration;

import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.enums.StatutDossier;
import com.universite.preinscription.repository.DossierPreinscriptionRepository;
import com.universite.preinscription.repository.UtilisateurRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DossierApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private DossierPreinscriptionRepository dossierRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Utilisateur candidat1;
    private Utilisateur candidat2;
    private Utilisateur candidatSansDossier;
    private Utilisateur candidatInactif;
    private Utilisateur administrateur;

    private DossierPreinscription dossier1;
    private DossierPreinscription dossier2;
    private DossierPreinscription dossier3;

    @BeforeEach
    void preparerDonnees() {

        candidat1 = creerUtilisateur(
                "Candidat1", Role.CANDIDAT, true
        );

        candidat2 = creerUtilisateur(
                "Candidat2", Role.CANDIDAT, true
        );

        candidatSansDossier = creerUtilisateur(
                "SansDossier", Role.CANDIDAT, true
        );

        candidatInactif = creerUtilisateur(
                "Inactif", Role.CANDIDAT, false
        );

        administrateur = creerUtilisateur(
                "Admin", Role.ADMIN, true
        );

        dossier1 = creerDossier(
                candidat1, StatutDossier.BROUILLON
        );

        dossier2 = creerDossier(
                candidat1, StatutDossier.SOUMIS
        );

        dossier3 = creerDossier(
                candidat2, StatutDossier.REJETE
        );
    }

    private Utilisateur creerUtilisateur(
            String nom,
            Role role,
            boolean actif) {

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom(nom);
        utilisateur.setPrenom("Test");

        utilisateur.setEmail(
                UUID.randomUUID() + "@example.com"
        );

        utilisateur.setTelephone("699123456");

        utilisateur.setMotDePasse(
                passwordEncoder.encode("Test@123456")
        );

        utilisateur.setRole(role);
        utilisateur.setActif(actif);

        return utilisateurRepository.saveAndFlush(
                utilisateur
        );
    }

    private DossierPreinscription creerDossier(
            Utilisateur candidat,
            StatutDossier statut) {

        DossierPreinscription dossier =
                new DossierPreinscription();

        dossier.setCandidat(candidat);
        dossier.setStatut(statut);

        if (statut == StatutDossier.SOUMIS) {

            dossier.setCodeSuivi(
                    "PREINS-" + UUID.randomUUID()
            );

            dossier.setDateSoumission(
                    java.time.LocalDateTime.now()
            );
        }

        if (statut == StatutDossier.REJETE) {
            dossier.setMotifRejet("Document illisible.");
        }

        return dossierRepository.saveAndFlush(dossier);
    }

    @Test
    void doitRefuserLaListeSansAuthentification()
            throws Exception {

        mockMvc.perform(get("/candidat/dossiers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserLaConsultationSansAuthentification()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier1.getId())
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void doitListerUniquementLesDossiersPersonnels()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id")
                .value(dossier2.getId()))
        .andExpect(jsonPath("$[1].id")
                .value(dossier1.getId()));
    }

    @Test
    void doitRetournerUneListeVide()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .with(user(candidatSansDossier.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void doitConsulterUnDossierPersonnel()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier1.getId())
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id")
                .value(dossier1.getId()))
        .andExpect(jsonPath("$.statut")
                .value("BROUILLON"))
        .andExpect(jsonPath("$.dateCreation").exists())
        .andExpect(jsonPath("$.dateModification").exists())
        .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void doitRefuserLeDossierDUnAutreCandidat()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier3.getId())
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserUnDossierInexistant()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        Long.MAX_VALUE)
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserUnIdentifiantNul()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/0")
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void doitRefuserUnIdentifiantNegatif()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/-1")
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void doitRefuserUnIdentifiantNonNumerique()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/abc")
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void doitRefuserLaListeAUnAdministrateur()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .with(user(administrateur.getEmail())
                                .roles("ADMIN"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLaConsultationAUnAdministrateur()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier1.getId())
                        .with(user(administrateur.getEmail())
                                .roles("ADMIN"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUnCandidatInactif()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .with(user(candidatInactif.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUnUtilisateurInexistant()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .with(user("inconnu@example.com")
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void neDoitPasExposerLesInformationsSensibles()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier1.getId())
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.candidat").doesNotHaveJsonPath())
        .andExpect(jsonPath("$.motDePasse").doesNotHaveJsonPath())
        .andExpect(jsonPath("$.email").doesNotHaveJsonPath())
        .andExpect(jsonPath("$.telephone").doesNotHaveJsonPath())
        .andExpect(jsonPath("$.candidatId").doesNotHaveJsonPath());
    }

    @Test
    void doitRetournerLeCodeDeSuivi()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier2.getId())
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statut").value("SOUMIS"))
        .andExpect(jsonPath("$.codeSuivi")
                .value(dossier2.getCodeSuivi()))
        .andExpect(jsonPath("$.dateSoumission").exists());
    }

    @Test
    void doitRetournerLeMotifDeRejetAuProprietaire()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers/{id}",
                        dossier3.getId())
                        .with(user(candidat2.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statut").value("REJETE"))
        .andExpect(jsonPath("$.motifRejet")
                .value("Document illisible."));
    }

    @Test
    void neDoitPasPermettreDeChoisirUnAutreCandidat()
            throws Exception {

        mockMvc.perform(
                get("/candidat/dossiers")
                        .param("candidatId",
                                candidat2.getId().toString())
                        .with(user(candidat1.getEmail())
                                .roles("CANDIDAT"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id")
                .value(dossier2.getId()))
        .andExpect(jsonPath("$[1].id")
                .value(dossier1.getId()));
    }
}
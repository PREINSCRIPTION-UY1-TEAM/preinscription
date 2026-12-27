package com.universite.preinscription.integration;

//import com.fasterxml.jackson.databind.ObjectMapper;
import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests d'intégration des routes HTTP A2 avec la base H2 de test. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void nettoyerBase() {
        utilisateurRepository.deleteAll();
    }

    @Test
    void inscriptionCreeUnCompteCandidatSansRetournerLeHash() throws Exception {
        InscriptionDTO dto = inscription("nouveau@uy1.cm", "Secret@2027");
        mockMvc.perform(post("/inscription").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.role").value("CANDIDAT"))
            .andExpect(jsonPath("$.email").value("nouveau@uy1.cm"))
            .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void inscriptionRefuseUnEmailDejaUtilise() throws Exception {
        utilisateurRepository.save(utilisateur("existant@uy1.cm", "Secret@2027", Role.CANDIDAT, true));
        InscriptionDTO dto = inscription("existant@uy1.cm", "Secret@2027");
        mockMvc.perform(post("/inscription").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isConflict());
    }

    @Test
    void connexionCandidatRetourneLaBonneDestination() throws Exception {
        utilisateurRepository.save(utilisateur("candidat@uy1.cm", "Secret@2027", Role.CANDIDAT, true));
        mockMvc.perform(post("/connexion").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"candidat@uy1.cm\",\"motDePasse\":\"Secret@2027\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("CANDIDAT"))
            .andExpect(jsonPath("$.redirection").value("/candidat/dashboard"))
            .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void connexionAdminRetourneLaBonneDestination() throws Exception {
        utilisateurRepository.save(utilisateur("admin@uy1.cm", "Secret@2027", Role.ADMIN, true));
        mockMvc.perform(post("/connexion").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@uy1.cm\",\"motDePasse\":\"Secret@2027\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("ADMIN"))
            .andExpect(jsonPath("$.redirection").value("/admin/dashboard"));
    }

    @Test
    void connexionRefuseUnMauvaisMotDePasse() throws Exception {
        utilisateurRepository.save(utilisateur("candidat@uy1.cm", "Secret@2027", Role.CANDIDAT, true));
        mockMvc.perform(post("/connexion").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"candidat@uy1.cm\",\"motDePasse\":\"Incorrect@2027\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void connexionRefuseUnCompteInactif() throws Exception {
        utilisateurRepository.save(utilisateur("inactif@uy1.cm", "Secret@2027", Role.CANDIDAT, false));
        mockMvc.perform(post("/connexion").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"inactif@uy1.cm\",\"motDePasse\":\"Secret@2027\"}"))
            .andExpect(status().isUnauthorized());
    }


    @Test
    void deconnexionInvalideLaSession() throws Exception {
        utilisateurRepository.save(utilisateur("sortie@uy1.cm", "Secret@2027", Role.CANDIDAT, true));
        MvcResult connexion = mockMvc.perform(post("/connexion").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"sortie@uy1.cm\",\"motDePasse\":\"Secret@2027\"}"))
            .andExpect(status().isOk())
            .andReturn();

        MockHttpSession session = (MockHttpSession) connexion.getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertNotNull(session);

        mockMvc.perform(post("/deconnexion").session(session).with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Déconnexion réussie."));

        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }

    private InscriptionDTO inscription(String email, String motDePasse) {
        InscriptionDTO dto = new InscriptionDTO();
        dto.setNom("Test"); dto.setPrenom("Candidat"); dto.setEmail(email);
        dto.setTelephone("+237699123456"); dto.setMotDePasse(motDePasse);
        dto.setConfirmationMotDePasse(motDePasse);
        return dto;
    }

    private Utilisateur utilisateur(String email, String motDePasse, Role role, boolean actif) {
        Utilisateur u = new Utilisateur();
        u.setNom("Compte"); u.setPrenom("Test"); u.setEmail(email);
        u.setTelephone("+237699123456");
        u.setMotDePasse(passwordEncoder.encode(motDePasse));
        u.setRole(role); u.setActif(actif);
        return u;
    }
}

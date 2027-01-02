
package com.universite.preinscription.integration;

import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.repository.UtilisateurRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration des formulaires HTML.
 *
 * Vérifie l'inscription, l'authentification,
 * la gestion des sessions et les autorisations.
 *
 * Projet : Préinscription UY1
 * Module : Interfaces publiques
 *
 * Les tests utilisent Spring Boot, MockMvc
 * et la base de données H2 de test.
 *
 * @Transactional annule les modifications
 * effectuées en base après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthPageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String email;

    private static final String MOT_DE_PASSE = "Test@2026";

    @BeforeEach
    void initialiser() {

        // Génère une adresse unique pour chaque test.
        email = UUID.randomUUID() + "@example.com";
    }

    // ==========================================
    // 1. INSCRIPTION HTML
    // ==========================================

    // Test 01 : création d'un compte candidat.
    @Test
    void doitInscrireUnNouveauCandidat() throws Exception {

        mockMvc.perform(formulaireInscription(
                        email, MOT_DE_PASSE, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/connexion?inscription=success"
                ));

        // Vérifie la création effective du compte dans H2.
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow();

        assertEquals("Test", utilisateur.getNom());
        assertEquals("Candidat", utilisateur.getPrenom());
        assertEquals(Role.CANDIDAT, utilisateur.getRole());
        assertTrue(utilisateur.isActif());
    }

    // Test 02 : protection du mot de passe.
    @Test
    void doitHacherLeMotDePasseLorsInscription()
            throws Exception {

        mockMvc.perform(formulaireInscription(
                        email, MOT_DE_PASSE, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow();

        // Le mot de passe ne doit jamais être stocké en clair.
        assertNotEquals(
                MOT_DE_PASSE,
                utilisateur.getMotDePasse()
        );

        // Vérifie que le hash correspond au mot de passe.
        assertTrue(passwordEncoder.matches(
                MOT_DE_PASSE,
                utilisateur.getMotDePasse()
        ));
    }

    // Test 03 : unicité de l'adresse email.
    @Test
    void doitRefuserUneAdresseEmailDejaUtilisee()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        long nombreAvant = utilisateurRepository.count();

        mockMvc.perform(formulaireInscription(
                        email, MOT_DE_PASSE, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/inscription"))
                .andExpect(model().attributeExists(
                        "erreurInscription"
                ));

        // Aucun deuxième compte ne doit être créé.
        assertEquals(
                nombreAvant,
                utilisateurRepository.count()
        );
    }

    // Test 04 : confirmation du mot de passe.
    @Test
    void doitRefuserDesMotsDePasseDifferents()
            throws Exception {

        mockMvc.perform(formulaireInscription(
                        email, MOT_DE_PASSE, "Autre@2026")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/inscription"))
                .andExpect(model().attributeExists(
                        "erreurInscription"
                ));

        assertFalse(utilisateurRepository.existsByEmail(email));
    }

    // Test 05 : validation du format de l'adresse email.
    @Test
    void doitRefuserUneAdresseEmailInvalide()
            throws Exception {

        mockMvc.perform(formulaireInscription(
                        "email-invalide",
                        MOT_DE_PASSE,
                        MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/inscription"))
                .andExpect(model().attributeHasFieldErrors(
                        "inscriptionDTO", "email"
                ));

        assertFalse(utilisateurRepository.existsByEmail(
                "email-invalide"
        ));
    }

    // Test 06 : longueur minimale du mot de passe.
    @Test
    void doitRefuserUnMotDePasseTropCourt()
            throws Exception {

        mockMvc.perform(formulaireInscription(
                        email, "abc", "abc")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/inscription"))
                .andExpect(model().attributeHasFieldErrors(
                        "inscriptionDTO", "motDePasse"
                ));

        assertFalse(utilisateurRepository.existsByEmail(email));
    }

    // Test 07 : protection CSRF de l'inscription.
    @Test
    void doitRefuserInscriptionSansCsrf()
            throws Exception {

        // Une requête POST sans jeton CSRF doit être bloquée.
        mockMvc.perform(formulaireInscription(
                        email, MOT_DE_PASSE, MOT_DE_PASSE))
                .andExpect(status().isForbidden());

        assertFalse(utilisateurRepository.existsByEmail(email));
    }

    // ==========================================
    // 2. AUTHENTIFICATION HTML
    // ==========================================

    // Test 08 : connexion d'un candidat.
    @Test
    void doitConnecterUnCandidat()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        mockMvc.perform(formulaireConnexion(
                        email, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/candidat/dashboard"
                ))
                .andExpect(authenticated()
                        .withRoles("CANDIDAT"));
    }

    // Test 09 : connexion d'un administrateur.
    @Test
    void doitConnecterUnAdministrateur()
            throws Exception {

        creerUtilisateur(Role.ADMIN, true);

        mockMvc.perform(formulaireConnexion(
                        email, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/admin/dashboard"
                ))
                .andExpect(authenticated()
                        .withRoles("ADMIN"));
    }

    // Test 10 : refus d'un mot de passe incorrect.
    @Test
    void doitRefuserUnMotDePasseIncorrect()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        mockMvc.perform(formulaireConnexion(
                        email, "Mauvais@2026")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/connexion?error"
                ))
                .andExpect(unauthenticated());
    }

    // Test 11 : refus d'un compte inexistant.
    @Test
    void doitRefuserUnUtilisateurInexistant()
            throws Exception {

        mockMvc.perform(formulaireConnexion(
                        email, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/connexion?error"
                ))
                .andExpect(unauthenticated());
    }

    // Test 12 : refus d'un compte désactivé.
    @Test
    void doitRefuserUnCompteDesactive()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, false);

        mockMvc.perform(formulaireConnexion(
                        email, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/connexion?error"
                ))
                .andExpect(unauthenticated());
    }

    // Test 13 : normalisation de l'adresse email.
    @Test
    void doitNormaliserEmailLorsConnexion()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        // Simule une adresse saisie avec des espaces
        // et des lettres majuscules.
        String emailSaisi =
                "  " + email.toUpperCase(Locale.ROOT) + "  ";

        mockMvc.perform(formulaireConnexion(
                        emailSaisi, MOT_DE_PASSE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/candidat/dashboard"
                ))
                .andExpect(authenticated());
    }

    // Test 14 : protection CSRF de la connexion.
    @Test
    void doitRefuserConnexionSansCsrf()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        mockMvc.perform(formulaireConnexion(
                        email, MOT_DE_PASSE))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    // ==========================================
    // 3. SESSIONS ET AUTORISATIONS
    // ==========================================

    // Test 15 : conservation de l'authentification.
    @Test
    void doitConserverAuthentificationDansSession()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        MockHttpSession session = connecterUtilisateur();

        // Réutilise la session issue de la connexion.
        mockMvc.perform(get("/api/formations")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(authenticated()
                        .withRoles("CANDIDAT"));
    }

    // Test 16 : interdiction de l'espace administrateur.
    @Test
    void doitInterdireEspaceAdminAuCandidatConnecte()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        MockHttpSession session = connecterUtilisateur();

        // Un candidat connecté ne possède pas les droits ADMIN.
        mockMvc.perform(get("/admin/campagnes")
                        .session(session))
                .andExpect(status().isForbidden());
    }

    // Test 17 : accès autorisé à l'administrateur.
    @Test
    void doitAutoriserEspaceAdminApresConnexion()
            throws Exception {

        creerUtilisateur(Role.ADMIN, true);

        MockHttpSession session = connecterUtilisateur();

        mockMvc.perform(get("/admin/campagnes")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(authenticated()
                        .withRoles("ADMIN"));
    }

    // Test 18 : protection contre la fixation de session.
    @Test
    void doitChangerIdentifiantSessionLorsConnexion()
            throws Exception {

        creerUtilisateur(Role.CANDIDAT, true);

        // Simule une session existante avant authentification.
        MockHttpSession ancienneSession = new MockHttpSession();

        String ancienIdentifiant = ancienneSession.getId();

        MvcResult resultat = mockMvc.perform(
                        formulaireConnexion(email, MOT_DE_PASSE)
                                .session(ancienneSession)
                                .with(csrf())
                                .with(request -> {

                                    // Simule un navigateur présentant
                                    // un identifiant de session valide.
                                    request.setRequestedSessionId(
                                            ancienIdentifiant
                                    );

                                    request.setRequestedSessionIdValid(
                                            true
                                    );

                                    request.setRequestedSessionIdFromCookie(
                                            true
                                    );

                                    return request;
                                }))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/candidat/dashboard"
                ))
                .andExpect(authenticated()
                        .withRoles("CANDIDAT"))
                .andReturn();

        // Récupère la session après authentification.
        MockHttpSession nouvelleSession =
                (MockHttpSession) resultat
                        .getRequest()
                        .getSession(false);

        assertNotNull(nouvelleSession);

        // L'identifiant doit être renouvelé après connexion.
        assertNotEquals(
                ancienIdentifiant,
                nouvelleSession.getId(),
                "L'identifiant de session doit changer après connexion."
        );
    }

    // ==========================================
    // 4. METHODES UTILITAIRES
    // ==========================================

    /**
     * Construit une requête d'inscription HTML.
     * Reproduit les champs du formulaire Thymeleaf.
     */
    private MockHttpServletRequestBuilder formulaireInscription(
            String adresseEmail,
            String motDePasse,
            String confirmation) {

        return post("/inscription-form")
                .contentType(
                        "application/x-www-form-urlencoded"
                )
                .param("nom", "Test")
                .param("prenom", "Candidat")
                .param("email", adresseEmail)
                .param("telephone", "+237699123456")
                .param("motDePasse", motDePasse)
                .param("confirmationMotDePasse", confirmation);
    }

    /**
     * Construit une requête de connexion HTML.
     */
    private MockHttpServletRequestBuilder formulaireConnexion(
            String adresseEmail,
            String motDePasse) {

        return post("/connexion-form")
                .contentType(
                        "application/x-www-form-urlencoded"
                )
                .param("username", adresseEmail)
                .param("password", motDePasse);
    }

    /**
     * Enregistre un utilisateur de test dans H2
     * avec un rôle et un état d'activation précis.
     */
    private Utilisateur creerUtilisateur(
            Role role,
            boolean actif) {

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom("Test");
        utilisateur.setPrenom("Candidat");
        utilisateur.setEmail(email);
        utilisateur.setTelephone("+237699123456");

        // Utilise le véritable encodeur BCrypt du projet.
        utilisateur.setMotDePasse(
                passwordEncoder.encode(MOT_DE_PASSE)
        );

        utilisateur.setRole(role);
        utilisateur.setActif(actif);

        return utilisateurRepository.saveAndFlush(utilisateur);
    }

    /**
     * Effectue une véritable authentification
     * et récupère la session HTTP correspondante.
     */
    private MockHttpSession connecterUtilisateur()
            throws Exception {

        MvcResult resultat = mockMvc.perform(
                        formulaireConnexion(email, MOT_DE_PASSE)
                                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) resultat
                        .getRequest()
                        .getSession(false);

        assertNotNull(session);

        return session;
    }
}

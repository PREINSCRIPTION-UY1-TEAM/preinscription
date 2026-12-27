
package com.universite.preinscription.integration;

import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.repository.UtilisateurRepository;
import com.universite.preinscription.service.UtilisateurService;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

// Importation des outils de test JUnit
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

// Importation des outils de test Spring Boot
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration du processus de création
 * d'un compte candidat.
 *
 * Contrairement aux tests unitaires, cette classe
 * utilise les véritables composants de l'application :
 *
 * - UtilisateurService ;
 * - UtilisateurRepository ;
 * - PasswordEncoder ;
 * - Hibernate et la base de données H2.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
@SpringBootTest
@Transactional
class InscriptionIntegrationTest {

    // =====================================================
    // INJECTION DES COMPOSANTS REELS
    // =====================================================

    /**
     * Service réel chargé de la création des comptes.
     */
    @Autowired
    private UtilisateurService utilisateurService;

    /**
     * Repository réel permettant d'interroger H2.
     */
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    /**
     * Encodeur BCrypt configuré dans PasswordConfig.
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Gestionnaire de persistance JPA.
     *
     * Permet notamment de vider le contexte de persistance
     * pour obliger Hibernate à relire la base de données.
     */
    @Autowired
    private EntityManager entityManager;


    // =====================================================
    // INITIALISATION DES DONNEES DE TEST
    // =====================================================

    private InscriptionDTO dto;

    /**
     * Prépare un formulaire valide avant chaque test.
     *
     * Les données utilisées sont entièrement fictives.
     */
    @BeforeEach
    void initialiser() {

        dto = new InscriptionDTO();

        dto.setNom("Kamga");
        dto.setPrenom("Paul");
        dto.setEmail("integration@example.com");
        dto.setTelephone("+237699123456");
        dto.setMotDePasse("Etudiant@2027");
        dto.setConfirmationMotDePasse("Etudiant@2027");
    }


    // =====================================================
    // TEST 1 : ENREGISTREMENT REEL DANS H2
    // =====================================================

    /**
     * Vérifie qu'un compte candidat est réellement
     * enregistré et récupérable dans la base H2.
     */
    @Test
    @DisplayName("Enregistrement réel d'un candidat dans H2")
    void enregistrerCandidatDansBase() {

        // Création du compte à travers le service réel.
        Utilisateur utilisateur =
                utilisateurService.inscrire(dto);

        // Vérification de la génération automatique
        // de l'identifiant par JPA.
        assertNotNull(utilisateur.getId());

        // Vérification de la date de création.
        assertNotNull(utilisateur.getDateCreation());

        Long id = utilisateur.getId();

        // Vide le contexte de persistance afin que
        // la prochaine recherche interroge la BDD.
        entityManager.clear();

        // Recherche du candidat dans la base de données.
        Utilisateur utilisateurEnregistre =
                utilisateurRepository.findById(id)
                    .orElseThrow();

        // Vérification des informations persistées.
        assertEquals("Kamga",
                utilisateurEnregistre.getNom());

        assertEquals("Paul",
                utilisateurEnregistre.getPrenom());

        assertEquals("integration@example.com",
                utilisateurEnregistre.getEmail());

        assertEquals(Role.CANDIDAT,
                utilisateurEnregistre.getRole());

        assertTrue(utilisateurEnregistre.isActif());
    }


    // =====================================================
    // TEST 2 : HACHAGE DU MOT DE PASSE EN BDD
    // =====================================================

    /**
     * Vérifie que le mot de passe enregistré dans H2
     * est réellement haché avec BCrypt.
     */
    @Test
    @DisplayName("Stockage sécurisé du mot de passe")
    void verifierMotDePasseEnregistre() {

        Utilisateur utilisateur =
                utilisateurService.inscrire(dto);

        Long id = utilisateur.getId();

        // Force la prochaine lecture depuis la BDD.
        entityManager.clear();

        Utilisateur utilisateurEnregistre =
                utilisateurRepository.findById(id)
                    .orElseThrow();

        String hash =
                utilisateurEnregistre.getMotDePasse();

        // Le mot de passe original ne doit pas être stocké.
        assertNotEquals(dto.getMotDePasse(), hash);

        // BCrypt doit reconnaître le mot de passe correct.
        assertTrue(
            passwordEncoder.matches(
                dto.getMotDePasse(), hash
            )
        );

        // Un mauvais mot de passe doit être refusé.
        assertFalse(
            passwordEncoder.matches(
                "MauvaisMotDePasse", hash
            )
        );
    }


    // =====================================================
    // TEST 3 : INTERDICTION DES DOUBLONS
    // =====================================================

    /**
     * Vérifie qu'une adresse email déjà enregistrée
     * ne permet pas de créer un deuxième compte.
     */
    @Test
    @DisplayName("Interdiction des comptes en double")
    void refuserEmailDejaUtilise() {

        // Première inscription autorisée.
        utilisateurService.inscrire(dto);

        // Nombre de comptes après la première inscription.
        long nombreAvant =
                utilisateurRepository.count();

        // Deuxième inscription avec la même adresse.
        assertThrows(
            EmailDejaUtiliseException.class,
            () -> utilisateurService.inscrire(dto)
        );

        // Aucun compte supplémentaire ne doit être créé.
        assertEquals(
            nombreAvant,
            utilisateurRepository.count()
        );
    }


    // =====================================================
    // TEST 4 : VALIDATION REELLE DU DTO
    // =====================================================

    /**
     * Vérifie que Spring applique réellement
     * les annotations de validation du DTO.
     */
    @Test
    @DisplayName("Refus d'une adresse email invalide")
    void refuserEmailInvalide() {

        // Remplacement de l'email valide par un email incorrect.
        dto.setEmail("adresse-invalide");

        long nombreAvant =
                utilisateurRepository.count();

        // La validation doit interrompre l'inscription.
        assertThrows(
            ConstraintViolationException.class,
            () -> utilisateurService.inscrire(dto)
        );

        // Vérifie qu'aucun compte n'a été créé.
        assertEquals(
            nombreAvant,
            utilisateurRepository.count()
        );
    }


    // =====================================================
    // TEST 5 : CHAMP OBLIGATOIRE
    // =====================================================

    /**
     * Vérifie que le nom du candidat est obligatoire,
     * conformément à l'annotation @NotBlank.
     */
    @Test
    @DisplayName("Refus d'une inscription sans nom")
    void refuserNomVide() {

        dto.setNom("");

        long nombreAvant =
                utilisateurRepository.count();

        assertThrows(
            ConstraintViolationException.class,
            () -> utilisateurService.inscrire(dto)
        );

        assertEquals(
            nombreAvant,
            utilisateurRepository.count()
        );
    }
}

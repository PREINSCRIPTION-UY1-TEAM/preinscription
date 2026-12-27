
package com.universite.preinscription.service;

import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.repository.UtilisateurRepository;

// Importation des outils de test JUnit
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;

// Importation des outils de simulation Mockito
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;
import java.sql.SQLException;

/**
 * Tests unitaires du service de gestion des utilisateurs.
 *
 * Cette classe permet de vérifier les règles métier
 * de UtilisateurService sans utiliser une véritable
 * base de données.
 *
 * Les dépendances du service sont simulées avec Mockito.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    // =====================================================
    // DEPENDANCES SIMULEES
    // =====================================================

    /**
     * Simulation du Repository.
     *
     * Mockito remplace les opérations réelles
     * de communication avec la base de données.
     */
    @Mock
    private UtilisateurRepository utilisateurRepository;

    /**
     * Simulation de l'encodeur de mots de passe.
     */
    @Mock
    private PasswordEncoder passwordEncoder;

    /**
     * Service que nous souhaitons tester.
     *
     * Mockito injecte automatiquement les deux
     * dépendances simulées dans son constructeur.
     */
    @InjectMocks
    private UtilisateurService utilisateurService;


    // =====================================================
    // DONNEES DE TEST
    // =====================================================

    private InscriptionDTO dto;

    /**
     * Initialise un formulaire d'inscription valide.
     *
     * Cette méthode est exécutée avant chaque test
     * afin que les tests restent indépendants.
     */
    @BeforeEach
    void initialiser() {

        dto = new InscriptionDTO();

        dto.setNom("Kamga");
        dto.setPrenom("Paul");
        dto.setEmail("paul@example.com");
        dto.setTelephone("+237699123456");
        dto.setMotDePasse("Etudiant@2027");
        dto.setConfirmationMotDePasse("Etudiant@2027");
    }


    // =====================================================
    // TEST 1 : INSCRIPTION VALIDE
    // =====================================================

    /**
     * Vérifie qu'un candidat peut créer un compte
     * lorsque toutes les conditions métier sont respectées.
     */
    @Test
    @DisplayName("Inscription réussie avec des données valides")
    void inscrireAvecDonneesValides() {

        // Simulation d'une adresse email disponible.
        when(utilisateurRepository.existsByEmail(
                dto.getEmail())).thenReturn(false);

        // Simulation du hachage du mot de passe.
        when(passwordEncoder.encode(dto.getMotDePasse()))
                .thenReturn("mot_de_passe_hache_simule");

        // Simulation de l'enregistrement dans la BDD.
        // Mockito retourne l'utilisateur reçu en argument.
        when(utilisateurRepository.saveAndFlush(
                any(Utilisateur.class)))
                .thenAnswer(invocation ->
                    invocation.getArgument(0));

        // Exécution de la méthode à tester.
        Utilisateur resultat =
                utilisateurService.inscrire(dto);

        // Vérification des informations enregistrées.
        assertNotNull(resultat);
        assertEquals("Kamga", resultat.getNom());
        assertEquals("Paul", resultat.getPrenom());
        assertEquals("paul@example.com", resultat.getEmail());
        assertEquals("+237699123456", resultat.getTelephone());

        // Vérification du rôle et de l'état du compte.
        assertEquals(Role.CANDIDAT, resultat.getRole());
        assertTrue(resultat.isActif());

        // Vérification que le mot de passe original
        // n'est pas transmis au Repository.
        assertEquals(
            "mot_de_passe_hache_simule",
            resultat.getMotDePasse()
        );

        assertNotEquals(
            dto.getMotDePasse(),
            resultat.getMotDePasse()
        );

        // Vérification des appels aux dépendances.
        verify(passwordEncoder)
                .encode(dto.getMotDePasse());

        verify(utilisateurRepository)
                .saveAndFlush(resultat);
    }


    // =====================================================
    // TEST 2 : EMAIL DEJA UTILISE
    // =====================================================

    /**
     * Vérifie qu'un candidat ne peut pas créer
     * un deuxième compte avec la même adresse email.
     */
    @Test
    @DisplayName("Refus d'une adresse email déjà utilisée")
    void inscrireAvecEmailExistant() {

        // Simulation d'un email déjà enregistré.
        when(utilisateurRepository.existsByEmail(
                dto.getEmail())).thenReturn(true);

        // Vérification du déclenchement de l'exception.
        assertThrows(
            EmailDejaUtiliseException.class,
            () -> utilisateurService.inscrire(dto)
        );

        // Aucun mot de passe ne doit être haché.
        verifyNoInteractions(passwordEncoder);

        // Aucun utilisateur ne doit être enregistré.
        verify(utilisateurRepository, never())
                .saveAndFlush(any(Utilisateur.class));
    }


    // =====================================================
    // TEST 3 : MOTS DE PASSE DIFFERENTS
    // =====================================================

    /**
     * Vérifie que le service refuse l'inscription
     * lorsque les deux mots de passe sont différents.
     */
    @Test
    @DisplayName("Refus des mots de passe différents")
    void inscrireAvecMotsDePasseDifferents() {

        dto.setConfirmationMotDePasse("AutreMotDePasse");

        when(utilisateurRepository.existsByEmail(
                dto.getEmail())).thenReturn(false);

        assertThrows(
            IllegalArgumentException.class,
            () -> utilisateurService.inscrire(dto)
        );

        // Vérifie qu'aucune insertion n'a été effectuée.
        verify(utilisateurRepository, never())
                .saveAndFlush(any(Utilisateur.class));

        verifyNoInteractions(passwordEncoder);
    }


    // =====================================================
    // TEST 4 : LIMITE DE 72 OCTETS
    // =====================================================

    /**
     * Vérifie le respect de la limite BCrypt.
     *
     * Le caractère é occupe deux octets en UTF-8.
     * 40 caractères é représentent donc 80 octets.
     */
    @Test
    @DisplayName("Refus d'un mot de passe supérieur à 72 octets")
    void inscrireAvecMotDePasseTropLong() {

        String motDePasse = "é".repeat(40);

        dto.setMotDePasse(motDePasse);
        dto.setConfirmationMotDePasse(motDePasse);

        when(utilisateurRepository.existsByEmail(
                dto.getEmail())).thenReturn(false);

        assertThrows(
            IllegalArgumentException.class,
            () -> utilisateurService.inscrire(dto)
        );

        verify(utilisateurRepository, never())
                .saveAndFlush(any(Utilisateur.class));

        verifyNoInteractions(passwordEncoder);
    }


    // =====================================================
    // TEST 5 : NORMALISATION DE L'EMAIL
    // =====================================================

    /**
     * Vérifie que les adresses email sont enregistrées
     * en minuscules, indépendamment de leur casse initiale.
     */
    @Test
    @DisplayName("Normalisation de l'adresse email")
    void inscrireAvecEmailEnMajuscules() {

        dto.setEmail("PAUL@EXAMPLE.COM");

        when(utilisateurRepository.existsByEmail(
                "paul@example.com")).thenReturn(false);

        when(passwordEncoder.encode(dto.getMotDePasse()))
                .thenReturn("hash_simule");

        when(utilisateurRepository.saveAndFlush(
                any(Utilisateur.class)))
                .thenAnswer(invocation ->
                    invocation.getArgument(0));

        Utilisateur resultat =
                utilisateurService.inscrire(dto);

        assertEquals(
            "paul@example.com",
            resultat.getEmail()
        );

        // Vérifie que la recherche de doublons utilise
        // également l'adresse normalisée.
        verify(utilisateurRepository)
                .existsByEmail("paul@example.com");
    }


    // =====================================================
    // TEST 6 : RECHERCHE PAR EMAIL
    // =====================================================

    /**
     * Vérifie la récupération d'un utilisateur
     * à partir de son adresse email.
     */
    @Test
    @DisplayName("Recherche d'un utilisateur par email")
    void rechercherParEmail() {

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail("paul@example.com");

        when(utilisateurRepository.findByEmail(
                "paul@example.com"))
                .thenReturn(Optional.of(utilisateur));

        Optional<Utilisateur> resultat =
                utilisateurService.rechercherParEmail(
                    "PAUL@EXAMPLE.COM"
                );

        assertTrue(resultat.isPresent());
        assertEquals(utilisateur, resultat.get());
    }


    // =====================================================
    // TEST 7 : UTILISATEUR INTROUVABLE
    // =====================================================

    /**
     * Vérifie que le service retourne un Optional vide
     * lorsqu'aucun utilisateur ne correspond à l'email.
     */
    @Test
    @DisplayName("Recherche d'un utilisateur inexistant")
    void rechercherEmailInexistant() {

        when(utilisateurRepository.findByEmail(
                "inconnu@example.com"))
                .thenReturn(Optional.empty());

        Optional<Utilisateur> resultat =
                utilisateurService.rechercherParEmail(
                    "inconnu@example.com"
                );

        assertTrue(resultat.isEmpty());
    }


    // =====================================================
    // TEST 8 : RECHERCHE PAR IDENTIFIANT
    // =====================================================

    /**
     * Vérifie la récupération d'un utilisateur
     * à partir de son identifiant.
     */
    @Test
    @DisplayName("Recherche d'un utilisateur par identifiant")
    void rechercherParId() {

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom("Kamga");

        when(utilisateurRepository.findById(1L))
                .thenReturn(Optional.of(utilisateur));

        Optional<Utilisateur> resultat =
                utilisateurService.rechercherParId(1L);

        assertTrue(resultat.isPresent());
        assertEquals(utilisateur, resultat.get());
    }


    // =====================================================
    // TEST 9 : EXISTENCE D'UN EMAIL
    // =====================================================

    /**
     * Vérifie que le service détecte correctement
     * une adresse email déjà enregistrée.
     */
    @Test
    @DisplayName("Vérification de l'existence d'un email")
    void verifierExistenceEmail() {

        when(utilisateurRepository.existsByEmail(
                "paul@example.com")).thenReturn(true);

        assertTrue(
            utilisateurService.existeParEmail(
                "PAUL@EXAMPLE.COM"
            )
        );
    }


    // =====================================================
    // TEST 10 : HACHAGE REEL AVEC BCRYPT
    // =====================================================

    /**
     * Vérifie le fonctionnement réel de BCrypt,
     * indépendamment de l'encodeur simulé par Mockito.
     */
    @Test
    @DisplayName("Vérification du hachage BCrypt")
    void verifierHachageBCrypt() {

        // Création d'un véritable encodeur BCrypt.
        PasswordEncoder encodeur =
                new BCryptPasswordEncoder(12);

        String motDePasse = "Etudiant@2027";

        // Hachage du mot de passe original.
        String hash = encodeur.encode(motDePasse);

        // Le résultat doit être différent du mot de passe.
        assertNotEquals(motDePasse, hash);

        // Le bon mot de passe doit être reconnu.
        assertTrue(encodeur.matches(motDePasse, hash));

        // Un mauvais mot de passe doit être refusé.
        assertFalse(encodeur.matches("Incorrect123", hash));
    }


    /**
     * Vérifie que le service transforme une violation
     * de la contrainte d'unicité de l'email en une
     * exception métier.
     *
     * Ce test simule une inscription concurrente :
     * l'email semble disponible lors de la vérification,
     * mais devient indisponible au moment de l'insertion.
     */
    @Test
    @DisplayName("Gestion d'un doublon lors de l'insertion")
    void refuserDoublonLorsInsertion() {

        // 1. L'adresse email semble encore disponible.
        when(utilisateurRepository.existsByEmail(
                dto.getEmail()))
            .thenReturn(false);

        // 2. Simulation du hachage du mot de passe.
        when(passwordEncoder.encode(dto.getMotDePasse()))
            .thenReturn("mot-de-passe-hache");

        // 3. Simulation d'une violation SQL d'unicité.
        ConstraintViolationException violation =
            new ConstraintViolationException(
                "Violation de la contrainte UNIQUE",
                new SQLException("Duplicate email", "23505"),
                "uk_utilisateurs_email"
            );

        // 4. Spring encapsule l'exception Hibernate.
        DataIntegrityViolationException exception =
            new DataIntegrityViolationException(
                "Erreur d'intégrité",
                violation
            );

        // 5. Simulation de l'échec de l'insertion.
        when(utilisateurRepository.saveAndFlush(
                any(Utilisateur.class)))
            .thenThrow(exception);

        // 6. Vérification de l'exception métier obtenue.
        EmailDejaUtiliseException resultat = assertThrows(
            EmailDejaUtiliseException.class,
            () -> utilisateurService.inscrire(dto)
        );

        // 7. Vérification du message destiné au candidat.
        assertEquals(
            "Cette adresse email est déjà utilisée.",
            resultat.getMessage()
        );

        // 8. Vérification de la conservation de la cause.
        assertSame(exception, resultat.getCause());
    }


    // =====================================================
    // TEST 12 : RECONNAISSANCE DE LA CONTRAINTE H2
    // =====================================================

    /**
     * Vérifie que le service reconnaît une variante
     * du nom de la contrainte d'unicité générée par H2.
     *
     * H2 peut ajouter un suffixe au nom de la contrainte
     * lors de la création de son index.
     */
    @Test
    @DisplayName("Reconnaissance de la contrainte H2")
    void reconnaitreContrainteH2() {

        // 1. Simulation d'une adresse email disponible.
        when(utilisateurRepository.existsByEmail(
                dto.getEmail()))
            .thenReturn(false);

        // 2. Simulation du hachage du mot de passe.
        when(passwordEncoder.encode(dto.getMotDePasse()))
            .thenReturn("mot-de-passe-hache");

        // 3. Simulation d'une violation de contrainte H2.
        ConstraintViolationException violation =
            new ConstraintViolationException(
                "Violation de contrainte",
                new SQLException("Duplicate email", "23505"),
                "PUBLIC.UK_UTILISATEURS_EMAIL_INDEX_7"
            );

        // 4. Encapsulation de l'exception Hibernate.
        DataIntegrityViolationException exception =
            new DataIntegrityViolationException(
                "Erreur d'intégrité",
                violation
            );

        // 5. Simulation de l'échec de l'enregistrement.
        when(utilisateurRepository.saveAndFlush(
                any(Utilisateur.class)))
            .thenThrow(exception);

        // 6. Vérification de l'exception métier.
        assertThrows(
            EmailDejaUtiliseException.class,
            () -> utilisateurService.inscrire(dto)
        );
    }


    // =====================================================
    // TEST 13 : CONSERVATION DES AUTRES ERREURS SQL
    // =====================================================

    /**
     * Vérifie qu'une violation de contrainte sans rapport
     * avec l'adresse email conserve son exception initiale.
     *
     * Cela évite de masquer les véritables problèmes
     * de persistance derrière une erreur de doublon.
     */
    @Test
    @DisplayName("Conservation des autres erreurs SQL")
    void conserverAutreErreurIntegrite() {

        // 1. Simulation d'une adresse email disponible.
        when(utilisateurRepository.existsByEmail(
                dto.getEmail()))
            .thenReturn(false);

        // 2. Simulation du hachage du mot de passe.
        when(passwordEncoder.encode(dto.getMotDePasse()))
            .thenReturn("mot-de-passe-hache");

        // 3. Simulation d'une autre violation SQL.
        ConstraintViolationException violation =
            new ConstraintViolationException(
                "Violation d'une autre contrainte",
                new SQLException("Constraint violation"),
                "autre_contrainte"
            );

        // 4. Encapsulation de l'exception technique.
        DataIntegrityViolationException exception =
            new DataIntegrityViolationException(
                "Erreur d'intégrité",
                violation
            );

        // 5. Simulation de l'échec de la persistance.
        when(utilisateurRepository.saveAndFlush(
                any(Utilisateur.class)))
            .thenThrow(exception);

        // 6. Récupération de l'exception déclenchée.
        DataIntegrityViolationException resultat =
            assertThrows(
                DataIntegrityViolationException.class,
                () -> utilisateurService.inscrire(dto)
            );

        // 7. Vérification que l'exception initiale
        // n'a pas été remplacée par une autre exception.
        assertSame(exception, resultat);
    }


}


package com.universite.preinscription.service;

import com.universite.preinscription.dto.InscriptionDTO;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.exception.EmailDejaUtiliseException;
import com.universite.preinscription.repository.UtilisateurRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

/**
 * Service responsable de la gestion des utilisateurs
 * de la plateforme de préinscription.
 *
 * Cette classe centralise les règles métier concernant :
 *
 * - la création des comptes candidats ;
 * - la vérification de l'unicité des emails ;
 * - la validation des mots de passe ;
 * - le hachage sécurisé des mots de passe ;
 * - la recherche des utilisateurs.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
@Service
@Validated
public class UtilisateurService {

    // =====================================================
    // DEPENDANCES
    // =====================================================

    /**
     * Repository permettant de communiquer avec
     * la table utilisateurs de la base de données.
     */
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Encodeur utilisé pour hacher les mots de passe
     * avant leur enregistrement.
     */
    private final PasswordEncoder passwordEncoder;


    // =====================================================
    // CONSTRUCTEUR ET INJECTION DE DEPENDANCES
    // =====================================================

    /**
     * Initialise le service avec ses dépendances.
     *
     * Spring injecte automatiquement les objets nécessaires
     * lors de la création du service.
     *
     * @param utilisateurRepository accès à la base de données
     * @param passwordEncoder encodeur des mots de passe
     */
    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {

        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // =====================================================
    // CREATION D'UN COMPTE CANDIDAT
    // =====================================================

    /**
     * Crée et enregistre un nouveau compte candidat.
     *
     * Cette méthode applique les règles de gestion avant
     * d'autoriser l'insertion dans la base de données.
     *
     * @param dto informations saisies dans le formulaire
     * @return utilisateur nouvellement enregistré
     * @throws EmailDejaUtiliseException si l'email existe
     * @throws IllegalArgumentException si les mots de passe
     *         ne correspondent pas ou dépassent la limite BCrypt
     */
    @Transactional
    public Utilisateur inscrire(
            @NotNull @Valid InscriptionDTO dto) {

        // 1. Normalisation de l'adresse email.
        // Evite de traiter deux variantes de casse
        // comme deux identifiants différents.
        String email = normaliserEmail(dto.getEmail());

        // 2. Vérification de l'unicité de l'adresse email.
        if (utilisateurRepository.existsByEmail(email)) {

            throw new EmailDejaUtiliseException(
                "Cette adresse email est déjà utilisée."
            );
        }

        // 3. Vérification de la confirmation du mot de passe.
        if (!dto.getMotDePasse().equals(
                dto.getConfirmationMotDePasse())) {

            throw new IllegalArgumentException(
                "Les mots de passe ne correspondent pas."
            );
        }

        // 4. Vérification de la limite de 72 octets de BCrypt.
        // Certains caractères occupent plusieurs octets.
        if (dto.getMotDePasse()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                "Le mot de passe dépasse la limite de 72 octets."
            );
        }

        // 5. Création d'une nouvelle instance de Utilisateur.
        Utilisateur utilisateur = new Utilisateur();

        // 6. Transfert des informations du DTO vers l'entité.
        utilisateur.setNom(dto.getNom().strip());
        utilisateur.setPrenom(dto.getPrenom().strip());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(dto.getTelephone().strip());

        // 7. Hachage du mot de passe.
        // Le mot de passe original ne doit jamais être
        // enregistré directement dans la base de données.
        utilisateur.setMotDePasse(
            passwordEncoder.encode(dto.getMotDePasse())
        );

        // 8. Attribution obligatoire du rôle CANDIDAT.
        // Un utilisateur ne peut pas choisir lui-même
        // de devenir administrateur lors de son inscription.
        utilisateur.setRole(Role.CANDIDAT);

        // 9. Activation du nouveau compte.
        utilisateur.setActif(true);

        
        // 10. Enregistrement sécurisé dans la base de données.
        //
        // Même après la vérification de l'adresse email,
        // une autre inscription peut avoir lieu simultanément.
        //
        // La contrainte UNIQUE de la base constitue donc
        // notre dernière protection contre les doublons.

        try {

            // Force l'exécution de l'insertion SQL afin
            // de détecter immédiatement une éventuelle
            // violation de contrainte.
            return utilisateurRepository.saveAndFlush(
                utilisateur
            );

        } catch (DataIntegrityViolationException exception) {

            // Vérifie que l'erreur concerne précisément
            // la contrainte d'unicité de l'adresse email.
            if (estViolationUniciteEmail(exception)) {

                // Transforme l'erreur technique en une
                // exception métier compréhensible par A2.
                throw new EmailDejaUtiliseException(
                    "Cette adresse email est déjà utilisée.",
                    exception
                );
            }

            // Si l'erreur concerne une autre contrainte,
            // elle ne doit pas être présentée comme
            // un problème d'adresse email.
            throw exception;
        }

    }


    // =====================================================
    // RECHERCHE DES UTILISATEURS
    // =====================================================

    /**
     * Recherche un utilisateur à partir de son adresse email.
     *
     * Cette méthode sera notamment utilisée par A2
     * lors de l'authentification.
     *
     * @param email adresse email recherchée
     * @return utilisateur trouvé ou Optional vide
     */
    @Transactional(readOnly = true)
    public Optional<Utilisateur> rechercherParEmail(String email) {

        return utilisateurRepository.findByEmail(
            normaliserEmail(email)
        );
    }

    /**
     * Vérifie si une adresse email est déjà enregistrée.
     *
     * @param email adresse email à vérifier
     * @return true si elle existe, false dans le cas contraire
     */
    @Transactional(readOnly = true)
    public boolean existeParEmail(String email) {

        return utilisateurRepository.existsByEmail(
            normaliserEmail(email)
        );
    }

    /**
     * Recherche un utilisateur à partir de son identifiant.
     *
     * Cette méthode pourra être utilisée par les autres
     * squads pour récupérer un candidat.
     *
     * @param id identifiant de l'utilisateur
     * @return utilisateur trouvé ou Optional vide
     */
    @Transactional(readOnly = true)
    public Optional<Utilisateur> rechercherParId(Long id) {

        return utilisateurRepository.findById(id);
    }


    // =====================================================
    // METHODES UTILITAIRES
    // =====================================================

    /**
     * Normalise une adresse email avant son utilisation.
     *
     * Supprime les espaces aux extrémités et convertit
     * l'adresse en minuscules selon notre convention.
     *
     * @param email adresse email à normaliser
     * @return adresse email normalisée
     */



    /**
     * Détermine si une exception de persistance provient
     * de la contrainte d'unicité de l'adresse email.
     *
     * Les exceptions Spring peuvent encapsuler plusieurs
     * exceptions techniques provenant de Hibernate
     * et du pilote JDBC.
     *
     * Cette méthode parcourt les causes successives
     * afin d'identifier la contrainte concernée.
     *
     * @param exception exception de persistance rencontrée
     * @return true si la contrainte email est concernée,
     *         false dans le cas contraire
     */
    private boolean estViolationUniciteEmail(
            Throwable exception) {

        Throwable cause = exception;

        // Parcours des différentes causes de l'exception.
        while (cause != null) {

            // Vérifie si la cause est une violation
            // de contrainte provenant de Hibernate.
            if (cause instanceof ConstraintViolationException violation) {

                // Récupération du nom de la contrainte SQL.
                String nomContrainte =
                    violation.getConstraintName();

                if (nomContrainte != null) {

                    // Normalisation pour tenir compte
                    // des différences de casse et de
                    // présentation entre les pilotes JDBC.
                    String nomNormalise = nomContrainte
                        .toLowerCase(Locale.ROOT)
                        .replace("\"", "")
                        .replace("`", "");

                    if (nomNormalise.matches(
                            ".*\\buk_utilisateurs_email\\b.*"
                        )
                        || nomNormalise.matches(
                            ".*\\buk_utilisateurs_email_index_[a-z0-9]+\\b.*"
                        )) {

                        return true;
                    }
                }
            }

            // Passage à la cause suivante.
            cause = cause.getCause();
        }

        // Aucune violation de la contrainte email
        // n'a été identifiée.
        return false;
    }


    private String normaliserEmail(String email) {

        return email.strip().toLowerCase(Locale.ROOT);
    }
}

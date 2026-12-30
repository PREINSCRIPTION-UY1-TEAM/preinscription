
package com.universite.preinscription.dto;

// Importation des annotations de validation des données
import jakarta.validation.constraints.*;

/**
 * DTO (Data Transfer Object) utilisé pour récupérer les
 * informations saisies dans le formulaire de création de compte.
 *
 * Cette classe permet de valider les données du candidat
 * avant leur traitement par UtilisateurService.
 *
 * Contrairement à l'entité Utilisateur, ce DTO n'est pas
 * directement enregistré dans la base de données.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
public class InscriptionDTO {

    // =====================================================
    // ATTRIBUTS ET CONTRAINTES DE VALIDATION
    // =====================================================

    /**
     * Nom de famille du candidat.
     * Ne doit pas être vide et ne doit pas dépasser
     * 100 caractères.
     */
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    /**
     * Prénom du candidat.
     */
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    private String prenom;

    /**
     * Adresse email utilisée comme identifiant de connexion.
     *
     * L'annotation @Email vérifie le format de l'adresse.
     * Son unicité sera vérifiée dans UtilisateurService.
     */
    @NotBlank(message = "L'adresse email est obligatoire")
    @Email(message = "L'adresse email est invalide")
    @Size(max = 254)
    private String email;

    /**
     * Numéro de téléphone du candidat.
     *
     * Le type String permet de conserver le préfixe
     * international, par exemple +237.
     *
     * L'expression régulière autorise :
     * - un signe + facultatif au début ;
     * - entre 9 et 15 chiffres.
     */
    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(
        regexp = "^\\+?[0-9]{9,15}$",
        message = "Le numéro de téléphone est invalide"
    )
    private String telephone;

    /**
     * Mot de passe saisi par le candidat.
     *
     * Il sera haché avec BCrypt dans UtilisateurService
     * avant son enregistrement dans la base de données.
     *
     * La limite BCrypt de 72 octets sera également
     * vérifiée dans le service.
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(
        min = 8,
        max = 72,
        message = "Le mot de passe doit contenir entre 8 et 72 caractères"
    )
    private String motDePasse;

    /**
     * Confirmation du mot de passe.
     *
     * Permet de vérifier que le candidat n'a pas commis
     * d'erreur lors de la saisie de son mot de passe.
     *
     * Cet attribut ne sera jamais enregistré dans la BDD.
     * La comparaison sera effectuée dans le service.
     */
    @NotBlank(message = "Veuillez confirmer votre mot de passe")
    private String confirmationMotDePasse;


    // =====================================================
    // CONSTRUCTEUR
    // =====================================================

    /**
     * Constructeur sans argument.
     *
     * Permet notamment à Spring MVC d'instancier le DTO
     * lors de la récupération des données du formulaire.
     */
    public InscriptionDTO() {
    }


    // =====================================================
    // GETTERS ET SETTERS
    // =====================================================

    // Retourne le nom du candidat
    public String getNom() {
        return nom;
    }

    // Modifie le nom du candidat
    public void setNom(String nom) {
        this.nom = nom;
    }

    // Retourne le prénom du candidat
    public String getPrenom() {
        return prenom;
    }

    // Modifie le prénom du candidat
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    // Retourne l'adresse email saisie
    public String getEmail() {
        return email;
    }

    // Modifie l'adresse email
    public void setEmail(String email) {
        this.email = email;
    }

    // Retourne le numéro de téléphone
    public String getTelephone() {
        return telephone;
    }

    // Modifie le numéro de téléphone
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    // Retourne le mot de passe saisi
    public String getMotDePasse() {
        return motDePasse;
    }

    // Modifie le mot de passe saisi
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    // Retourne la confirmation du mot de passe
    public String getConfirmationMotDePasse() {
        return confirmationMotDePasse;
    }

    // Modifie la confirmation du mot de passe
    public void setConfirmationMotDePasse(
            String confirmationMotDePasse) {
        this.confirmationMotDePasse = confirmationMotDePasse;
    }
}

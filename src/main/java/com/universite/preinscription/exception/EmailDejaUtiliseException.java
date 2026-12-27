
package com.universite.preinscription.exception;

/**
 * Exception personnalisée déclenchée lorsqu'un candidat
 * tente de créer un compte avec une adresse email
 * déjà enregistrée dans la base de données.
 *
 * Cette exception sera utilisée dans UtilisateurService
 * et interceptée dans AuthController afin de gérer
 * proprement les erreurs d'inscription.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
public class EmailDejaUtiliseException
        extends RuntimeException {

    // =====================================================
    // CONSTRUCTEUR
    // =====================================================

    /**
     * Initialise l'exception avec un message explicatif.
     *
     * @param message description de l'erreur rencontrée
     */
    public EmailDejaUtiliseException(String message) {

        // Transmet le message au constructeur
        // de la classe parente RuntimeException.
        super(message);
    }
}

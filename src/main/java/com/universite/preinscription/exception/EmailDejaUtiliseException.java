
package com.universite.preinscription.exception;

/**
 * Exception métier déclenchée lorsqu'un candidat
 * tente de créer un compte avec une adresse email
 * déjà enregistrée dans la base de données.
 *
 * Cette exception peut être déclenchée dans deux cas :
 *
 * - lorsque le service détecte un email déjà utilisé ;
 * - lorsque la base de données détecte une violation
 *   de la contrainte d'unicité de l'adresse email.
 *
 * Elle sera interceptée par AuthController afin
 * d'afficher un message compréhensible au candidat.
 *
 * Projet : Préinscription UY1
 * Sprint : 1
 * Squad : A
 * Responsable : A1 - Gestion des utilisateurs
 */
public class EmailDejaUtiliseException
        extends RuntimeException {

    // =====================================================
    // CONSTRUCTEURS
    // =====================================================

    /**
     * Initialise l'exception avec un message explicatif.
     *
     * Utilisé lorsque le service détecte directement
     * qu'une adresse email est déjà enregistrée.
     *
     * @param message description de l'erreur
     */
    public EmailDejaUtiliseException(String message) {

        super(message);
    }

    /**
     * Initialise l'exception avec un message explicatif
     * et conserve l'exception technique d'origine.
     *
     * Utilisé notamment lorsqu'une inscription concurrente
     * provoque une violation de la contrainte d'unicité.
     *
     * @param message description de l'erreur métier
     * @param cause exception technique d'origine
     */
    public EmailDejaUtiliseException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}

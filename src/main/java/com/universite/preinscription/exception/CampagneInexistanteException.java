package com.universite.preinscription.exception;

/**
 * Exception métier levée lorsqu'une campagne est demandée avec un identifiant
 * qui ne correspond à aucune campagne enregistrée en base de données.
 */
public class CampagneInexistanteException extends RuntimeException {

    public CampagneInexistanteException(String message) {
        super(message);
    }
}

package com.universite.preinscription.exception;

/**
 * Signale un conflit lors de l'ouverture d'une campagne.
 */
public class CampagneOuvertureConcurrenteException
        extends IllegalStateException {

    // Conserve la cause technique pour faciliter le diagnostic.
    public CampagneOuvertureConcurrenteException(Throwable cause) {

        super(
                "Une autre campagne a été ouverte simultanément. "
                        + "Veuillez actualiser les données et réessayer.",
                cause
        );
    }
}
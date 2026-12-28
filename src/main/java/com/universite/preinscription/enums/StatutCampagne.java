package com.universite.preinscription.enums;

/**
 * États possibles d'une campagne de préinscription.
 *
 * - BROUILLON : campagne créée mais pas encore publiée.
 * - OUVERTE : campagne publiée et susceptible d'accueillir des candidatures.
 * - FERMEE : campagne définitivement fermée à de nouvelles candidatures.
 */
public enum StatutCampagne {
    BROUILLON,
    OUVERTE,
    FERMEE
}

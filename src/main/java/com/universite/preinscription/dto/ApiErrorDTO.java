package com.universite.preinscription.dto;

import java.time.Instant;

/** Format uniforme des erreurs retournées par l'API. */
public record ApiErrorDTO(Instant horodatage, int statut, String erreur, String message) {
}

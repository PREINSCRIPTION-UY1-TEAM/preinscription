package com.universite.preinscription.dto;

import com.universite.preinscription.enums.StatutDossier;

import java.time.LocalDateTime;

public record DossierDTO(
        Long id,
        StatutDossier statut,
        LocalDateTime dateCreation,
        LocalDateTime dateModification,
        LocalDateTime dateSoumission,
        String codeSuivi,
        String motifRejet,
        Long version
) {
}
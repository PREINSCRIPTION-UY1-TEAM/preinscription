package com.universite.preinscription.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaiementDTO(
        @NotNull Long dossierId,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal montant,
        @NotBlank String reference,
        @NotNull LocalDate datePaiement,
        @NotBlank String cheminJustificatif
) {}
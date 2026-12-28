package com.universite.preinscription.service;

import com.universite.preinscription.entity.Paiement;
import com.universite.preinscription.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;

    public PaiementService(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    public Optional<Paiement> rechercherParDossier(Long dossierId) {
        return paiementRepository.findByDossier_Id(dossierId);
    }

    public boolean existeReference(String reference) {
        if (reference == null || reference.isBlank()) {
            return false;
        }
        return paiementRepository.existsByReference(reference.trim());
    }

    public boolean estMontantValide(BigDecimal montant) {
        return montant != null && montant.compareTo(BigDecimal.ZERO) > 0;
    }
}
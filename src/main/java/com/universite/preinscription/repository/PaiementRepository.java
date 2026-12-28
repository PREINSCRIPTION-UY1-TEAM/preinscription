package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    Optional<Paiement> findByDossier_Id(Long dossierId);
    boolean existsByReference(String reference);
}
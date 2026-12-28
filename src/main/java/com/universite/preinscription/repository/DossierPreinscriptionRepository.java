package com.universite.preinscription.repository;

import com.universite.preinscription.entity.DossierPreinscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DossierPreinscriptionRepository
        extends JpaRepository<DossierPreinscription, Long> {

    List<DossierPreinscription> findByCandidatId(Long candidatId);

    Optional<DossierPreinscription> findByIdAndCandidatId(Long id, Long candidatId);
}


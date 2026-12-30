package com.universite.preinscription.repository;

import com.universite.preinscription.entity.DossierPreinscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DossierPreinscriptionRepository
        extends JpaRepository<DossierPreinscription, Long> {

    List<DossierPreinscription> findByCandidatIdOrderByDateCreationDescIdDesc(
            Long candidatId
    );

    Optional<DossierPreinscription> findByIdAndCandidatId(
            Long id,
            Long candidatId
    );
}
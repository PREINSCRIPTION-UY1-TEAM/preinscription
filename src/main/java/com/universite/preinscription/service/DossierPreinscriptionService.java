package com.universite.preinscription.service;

import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.repository.DossierPreinscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DossierPreinscriptionService {

    private final DossierPreinscriptionRepository repository;

    public DossierPreinscriptionService(DossierPreinscriptionRepository repository) {
        this.repository = repository;
    }

    public List<DossierPreinscription> listerDossiersCandidat(Long candidatId) {
        return repository.findByCandidatId(candidatId);
    }

    public DossierPreinscription rechercherDossierCandidat(Long dossierId, Long candidatId) {
        return repository.findByIdAndCandidatId(dossierId, candidatId)
                .orElseThrow(() -> new IllegalArgumentException("Dossier introuvable."));
    }
}

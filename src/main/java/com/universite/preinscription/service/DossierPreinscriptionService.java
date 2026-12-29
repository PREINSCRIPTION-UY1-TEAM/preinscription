package com.universite.preinscription.service;

import com.universite.preinscription.dto.DossierDTO;
import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.exception.DossierIntrouvableException;
import com.universite.preinscription.repository.DossierPreinscriptionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DossierPreinscriptionService {

    private final DossierPreinscriptionRepository repository;

    public DossierPreinscriptionService(
            DossierPreinscriptionRepository repository) {
        this.repository = repository;
    }

    public List<DossierDTO> listerDossiersCandidat(Long candidatId) {

        verifierIdentifiant(candidatId);

        return repository
                .findByCandidatIdOrderByDateCreationDescIdDesc(candidatId)
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    public DossierDTO rechercherDossierCandidat(
            Long dossierId,
            Long candidatId) {

        verifierIdentifiant(dossierId);
        verifierIdentifiant(candidatId);

        DossierPreinscription dossier = repository
                .findByIdAndCandidatId(dossierId, candidatId)
                .orElseThrow(DossierIntrouvableException::new);

        return convertirEnDTO(dossier);
    }

    private void verifierIdentifiant(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant doit être strictement positif."
            );
        }
    }

    private DossierDTO convertirEnDTO(DossierPreinscription dossier) {

        return new DossierDTO(
                dossier.getId(),
                dossier.getStatut(),
                dossier.getDateCreation(),
                dossier.getDateModification(),
                dossier.getDateSoumission(),
                dossier.getCodeSuivi(),
                dossier.getMotifRejet(),
                dossier.getVersion()
        );
    }
}
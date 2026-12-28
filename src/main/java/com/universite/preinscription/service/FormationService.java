package com.universite.preinscription.service;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.repository.FormationRepository;

import jakarta.validation.Valid;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional
public class FormationService {

    private final FormationRepository formationRepository;

    public FormationService(FormationRepository formationRepository) {
        this.formationRepository = formationRepository;
    }

    public FormationDTO ajouterFormation(@Valid FormationDTO dto) {

        if (formationRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException(
                "Une formation avec ce code existe déjà."
            );
        }

        Formation formation = new Formation();

        formation.setCode(dto.getCode());
        formation.setNom(dto.getNom());
        formation.setNiveau(dto.getNiveau());
        formation.setActif(true);

        Formation formationEnregistree =
                formationRepository.save(formation);

        return convertirEnDTO(formationEnregistree);
    }

    @Transactional(readOnly = true)
    public List<FormationDTO> obtenirFormationsActives() {

        return formationRepository.findByActifTrue()
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormationDTO obtenirFormationParId(Long id) {

        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Formation introuvable."
                ));

        return convertirEnDTO(formation);
    }

    public FormationDTO modifierFormation(Long id, @Valid FormationDTO dto) {

        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Formation introuvable."
                ));

        Optional<Formation> formationExistante =
                formationRepository.findByCode(dto.getCode());

        if (formationExistante.isPresent()
                && !formationExistante.get().getId().equals(id)) {
            throw new IllegalArgumentException(
                "Ce code est déjà utilisé par une autre formation."
            );
        }

        formation.setCode(dto.getCode());
        formation.setNom(dto.getNom());
        formation.setNiveau(dto.getNiveau());

        Formation formationModifiee =
                formationRepository.save(formation);

        return convertirEnDTO(formationModifiee);
    }

    public FormationDTO desactiverFormation(Long id) {

        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Formation introuvable."
                ));

        formation.setActif(false);

        Formation formationDesactivee =
                formationRepository.save(formation);

        return convertirEnDTO(formationDesactivee);
    }

    private FormationDTO convertirEnDTO(Formation formation) {
        return new FormationDTO(
                formation.getId(),
                formation.getCode(),
                formation.getNom(),
                formation.getNiveau(),
                formation.isActif()
        );
    }
}
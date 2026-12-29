package com.universite.preinscription.service;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.exception.FormationIntrouvableException;
import com.universite.preinscription.exception.CodeFormationDejaUtiliseException;
import com.universite.preinscription.repository.FormationRepository;
import org.hibernate.exception.ConstraintViolationException;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Locale;

@Service
@Validated
@Transactional
public class FormationService {

    private final FormationRepository formationRepository;

    public FormationService(FormationRepository formationRepository) {
        this.formationRepository = formationRepository;
    }

    // Ajouter une nouvelle formation
    public FormationDTO ajouterFormation(@Valid FormationDTO dto) {

        String code = normaliserCode(dto.getCode());

        if (formationRepository.existsByCode(code)) {
            throw new CodeFormationDejaUtiliseException(
                "Une formation avec ce code existe déjà."
            );
        }

        Formation formation = new Formation();

        formation.setCode(code);
        formation.setNom(dto.getNom().strip());
        formation.setNiveau(dto.getNiveau().strip());
        formation.setActif(true);

        return enregistrerFormation(formation);
    }

    // Consulter les formations actives
    @Transactional(readOnly = true)
    public List<FormationDTO> obtenirFormationsActives() {

        return formationRepository.findByActifTrue()
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // Consulter toutes les formations
    @Transactional(readOnly = true)
    public List<FormationDTO> obtenirToutesLesFormations() {

        return formationRepository.findAll()
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // Rechercher une formation par son identifiant
    @Transactional(readOnly = true)
    public FormationDTO obtenirFormationParId(Long id) {

        return convertirEnDTO(rechercherFormation(id));
    }

    // Consulter uniquement une formation active
    @Transactional(readOnly = true)
    public FormationDTO obtenirFormationActiveParId(Long id) {

        Formation formation = rechercherFormation(id);

        if (!formation.isActif()) {
            throw new FormationIntrouvableException(
                "Formation active introuvable."
            );
        }

        return convertirEnDTO(formation);
    }

    // Modifier une formation
    public FormationDTO modifierFormation(
            Long id, @Valid FormationDTO dto) {

        Formation formation = rechercherFormation(id);

        String code = normaliserCode(dto.getCode());

        formationRepository.findByCode(code)
                .filter(existante -> !existante.getId().equals(id))
                .ifPresent(existante -> {
                    throw new CodeFormationDejaUtiliseException(
                        "Ce code est déjà utilisé par une autre formation."
                    );
                });

        formation.setCode(code);
        formation.setNom(dto.getNom().strip());
        formation.setNiveau(dto.getNiveau().strip());

        return enregistrerFormation(formation);
    }

    // Désactiver une formation
    public FormationDTO desactiverFormation(Long id) {

        Formation formation = rechercherFormation(id);

        formation.setActif(false);

        return enregistrerFormation(formation);
    }

    // Réactiver une formation
    public FormationDTO reactiverFormation(Long id) {

        Formation formation = rechercherFormation(id);

        formation.setActif(true);

        return enregistrerFormation(formation);
    }

    // Méthode interne de recherche
    private Formation rechercherFormation(Long id) {

        return formationRepository.findById(id)
                .orElseThrow(() ->
                    new FormationIntrouvableException(
                        "Formation introuvable."
                    )
                );
    }

    // Normalisation du code
    private String normaliserCode(String code) {

        return code.strip().toUpperCase(Locale.ROOT);
    }

    // Enregistrement et gestion des contraintes
    private FormationDTO enregistrerFormation(Formation formation) {

        try {

            return convertirEnDTO(
                formationRepository.saveAndFlush(formation)
            );

        } catch (DataIntegrityViolationException exception) {

            if (estViolationUniciteCode(exception)) {

                throw new CodeFormationDejaUtiliseException(
                    "Une formation avec ce code existe déjà.",
                    exception
                );
            }

            throw exception;
        }
    }

    // Conversion de l'entité en DTO
    private FormationDTO convertirEnDTO(Formation formation) {

        return new FormationDTO(
                formation.getId(),
                formation.getCode(),
                formation.getNom(),
                formation.getNiveau(),
                formation.isActif()
        );
    }

    private boolean estViolationUniciteCode(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String nomContrainte = violation.getConstraintName();

                if (nomContrainte != null) {

                    String nomNormalise = nomContrainte
                        .toLowerCase(Locale.ROOT)
                        .replace("\"", "")
                        .replace("`", "");

                    if (nomNormalise.matches(
                            ".*\\buk_formations_code\\b.*"
                        )
                        || nomNormalise.matches(
                            ".*\\buk_formations_code_index_[a-z0-9]+\\b.*"
                        )) {

                        return true;
                    }
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
}
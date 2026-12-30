package com.universite.preinscription.service;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.exception.CodeFormationDejaUtiliseException;
import com.universite.preinscription.exception.FormationIntrouvableException;
import com.universite.preinscription.repository.FormationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class FormationServiceTest {

    @Mock
    private FormationRepository formationRepository;

    @InjectMocks
    private FormationService formationService;

    private FormationDTO dto;
    private Formation formation;

    @BeforeEach
    void initialiser() {

        dto = new FormationDTO(
            null,
            "INFO-L1",
            "Informatique",
            "Licence 1",
            true
        );

        formation = new Formation();

        formation.setId(1L);
        formation.setCode("INFO-L1");
        formation.setNom("Informatique");
        formation.setNiveau("Licence 1");
        formation.setActif(true);
    }

    @Test
    @DisplayName("Création réussie d'une formation")
    void ajouterFormationValide() {

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(false);

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenAnswer(invocation -> {

                    Formation f = invocation.getArgument(0);
                    f.setId(1L);
                    return f;
                });

        FormationDTO resultat =
                formationService.ajouterFormation(dto);

        assertEquals(1L, resultat.getId());
        assertEquals("INFO-L1", resultat.getCode());
        assertEquals("Informatique", resultat.getNom());
        assertEquals("Licence 1", resultat.getNiveau());
        assertTrue(resultat.isActif());
    }

    @Test
    @DisplayName("Refus d'un code déjà utilisé")
    void refuserCodeExistant() {

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(true);

        assertThrows(
            CodeFormationDejaUtiliseException.class,
            () -> formationService.ajouterFormation(dto)
        );

        verify(formationRepository, never())
                .saveAndFlush(any(Formation.class));
    }

    @Test
    @DisplayName("Normalisation des données")
    void normaliserDonnees() {

        dto.setCode("info-l1");
        dto.setNom(" Informatique ");
        dto.setNiveau(" Licence 1 ");

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(false);

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FormationDTO resultat =
                formationService.ajouterFormation(dto);

        assertEquals("INFO-L1", resultat.getCode());
        assertEquals("Informatique", resultat.getNom());
        assertEquals("Licence 1", resultat.getNiveau());

        verify(formationRepository)
                .existsByCode("INFO-L1");
    }

    @Test
    @DisplayName("Consultation des formations actives")
    void consulterFormationsActives() {

        when(formationRepository.findByActifTrue())
                .thenReturn(List.of(formation));

        List<FormationDTO> resultat =
                formationService.obtenirFormationsActives();

        assertEquals(1, resultat.size());
        assertTrue(resultat.get(0).isActif());
    }

    @Test
    @DisplayName("Consultation de toutes les formations")
    void consulterToutesLesFormations() {

        Formation inactive = new Formation();
        inactive.setId(2L);
        inactive.setCode("MATH-L1");
        inactive.setNom("Mathématiques");
        inactive.setNiveau("Licence 1");
        inactive.setActif(false);

        when(formationRepository.findAll())
                .thenReturn(List.of(formation, inactive));

        List<FormationDTO> resultat =
                formationService.obtenirToutesLesFormations();

        assertEquals(2, resultat.size());
        assertTrue(resultat.get(0).isActif());
        assertFalse(resultat.get(1).isActif());
    }

    @Test
    @DisplayName("Recherche par identifiant")
    void rechercherFormation() {

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        FormationDTO resultat =
                formationService.obtenirFormationParId(1L);

        assertEquals("INFO-L1", resultat.getCode());
    }

    @Test
    @DisplayName("Formation inexistante")
    void refuserFormationInexistante() {

        when(formationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
            FormationIntrouvableException.class,
            () -> formationService.obtenirFormationParId(99L)
        );
    }

    @Test
    @DisplayName("Refus de consultation active d'une formation inactive")
    void refuserConsultationFormationInactive() {

        formation.setActif(false);

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        assertThrows(
            FormationIntrouvableException.class,
            () -> formationService.obtenirFormationActiveParId(1L)
        );
    }

    @Test
    @DisplayName("Modification réussie d'une formation")
    void modifierFormation() {

        dto.setNom("Informatique générale");

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(formationRepository.findByCode("INFO-L1"))
                .thenReturn(Optional.of(formation));

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FormationDTO resultat =
                formationService.modifierFormation(1L, dto);

        assertEquals("Informatique générale", resultat.getNom());
        assertEquals("INFO-L1", resultat.getCode());
    }

    @Test
    @DisplayName("Refus du code appartenant à une autre formation")
    void refuserModificationAvecCodeExistant() {

        Formation autre = new Formation();
        autre.setId(2L);
        autre.setCode("MATH-L1");

        dto.setCode("MATH-L1");

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(formationRepository.findByCode("MATH-L1"))
                .thenReturn(Optional.of(autre));

        assertThrows(
            CodeFormationDejaUtiliseException.class,
            () -> formationService.modifierFormation(1L, dto)
        );

        verify(formationRepository, never())
                .saveAndFlush(any(Formation.class));
    }

    @Test
    @DisplayName("Désactivation d'une formation")
    void desactiverFormation() {

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FormationDTO resultat =
                formationService.desactiverFormation(1L);

        assertFalse(resultat.isActif());
    }

    @Test
    @DisplayName("Réactivation d'une formation")
    void reactiverFormation() {

        formation.setActif(false);

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FormationDTO resultat =
                formationService.reactiverFormation(1L);

        assertTrue(resultat.isActif());
    }

    @Test
    @DisplayName("Gestion d'un doublon concurrent simulé")
    void refuserDoublonConcurrent() {

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(false);

        ConstraintViolationException violation =
            new ConstraintViolationException(
                "Violation UNIQUE",
                new SQLException("Duplicate code", "23505"),
                "uk_formations_code"
            );

        DataIntegrityViolationException exception =
            new DataIntegrityViolationException(
                "Erreur d'intégrité",
                violation
            );

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenThrow(exception);

        CodeFormationDejaUtiliseException resultat =
            assertThrows(
                CodeFormationDejaUtiliseException.class,
                () -> formationService.ajouterFormation(dto)
            );

        assertSame(exception, resultat.getCause());
    }

    @Test
    @DisplayName("Reconnaissance de la contrainte H2")
    void reconnaitreContrainteH2() {

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(false);

        ConstraintViolationException violation =
            new ConstraintViolationException(
                "Violation UNIQUE",
                new SQLException("Duplicate code", "23505"),
                "PUBLIC.UK_FORMATIONS_CODE_INDEX_7"
            );

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenThrow(
                    new DataIntegrityViolationException(
                        "Erreur d'intégrité", violation
                    )
                );

        assertThrows(
            CodeFormationDejaUtiliseException.class,
            () -> formationService.ajouterFormation(dto)
        );
    }

    @Test
    @DisplayName("Conservation des autres erreurs SQL")
    void conserverAutresErreursSQL() {

        when(formationRepository.existsByCode("INFO-L1"))
                .thenReturn(false);

        DataIntegrityViolationException exception =
            new DataIntegrityViolationException(
                "Autre erreur d'intégrité"
            );

        when(formationRepository.saveAndFlush(any(Formation.class)))
                .thenThrow(exception);

        DataIntegrityViolationException resultat =
            assertThrows(
                DataIntegrityViolationException.class,
                () -> formationService.ajouterFormation(dto)
            );

        assertSame(exception, resultat);
    }
}
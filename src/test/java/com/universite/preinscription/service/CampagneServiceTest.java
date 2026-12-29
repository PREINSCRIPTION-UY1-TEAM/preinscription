package com.universite.preinscription.service;

import com.universite.preinscription.dto.CampagneDTO;
import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;
import com.universite.preinscription.exception.CampagneInexistanteException;
import com.universite.preinscription.repository.CampagneRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Vérifie les règles métier de B1 indépendamment
 * de la base de données grâce à Mockito.
 */
@ExtendWith(MockitoExtension.class)
class CampagneServiceTest {

    @Mock
    private CampagneRepository campagneRepository;

    @InjectMocks
    private CampagneService campagneService;

    private CampagneDTO dto;
    private LocalDate aujourdHui;

    // Prépare des données valides avant chaque test.
    @BeforeEach
    void initialiser() {

        aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Douala")
        );

        dto = new CampagneDTO();

        dto.setLibelle("Préinscription Sciences");
        dto.setAnneeAcademique("2026-2027");
        dto.setDateDebut(aujourdHui.minusDays(1));
        dto.setDateFin(aujourdHui.plusDays(30));
    }

    // ==================== CREATION ====================

    // Test 1 : création avec le statut initial BROUILLON.
    @Test
    void creerCampagneValide() {

        when(campagneRepository.save(any(Campagne.class)))
                .thenAnswer(i -> i.getArgument(0));

        Campagne resultat =
                campagneService.creerCampagne(dto);

        assertNotNull(resultat);

        assertEquals(
                "Préinscription Sciences",
                resultat.getLibelle()
        );

        assertEquals(
                "2026-2027",
                resultat.getAnneeAcademique()
        );

        assertEquals(
                StatutCampagne.BROUILLON,
                resultat.getStatut()
        );

        verify(campagneRepository)
                .save(any(Campagne.class));
    }

    // Test 2 : refus d'une période inversée.
    @Test
    void refusePeriodeIncoherente() {

        dto.setDateDebut(aujourdHui.plusDays(10));
        dto.setDateFin(aujourdHui.plusDays(5));

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // Test 3 : refus de deux dates identiques.
    @Test
    void refuseDatesIdentiques() {

        dto.setDateDebut(aujourdHui);
        dto.setDateFin(aujourdHui);

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // Test 4 : refus d'une date absente.
    @Test
    void refuseDateAbsente() {

        dto.setDateFin(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // Test 5 : refus d'une année mal formatée.
    @Test
    void refuseFormatAnneeAcademiqueInvalide() {

        dto.setAnneeAcademique("2026/2027");

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // Test 6 : refus des années non consécutives.
    @Test
    void refuseAnneesNonConsecutives() {

        dto.setAnneeAcademique("2026-2030");

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // Test 7 : refus d'un libellé vide.
    @Test
    void refuseLibelleVide() {

        dto.setLibelle("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto)
        );

        verifyNoInteractions(campagneRepository);
    }

    // ================== MODIFICATION ==================

    // Test 8 : modification d'une campagne existante.
    @Test
    void modifierCampagneExistante() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        when(campagneRepository.save(campagne))
                .thenReturn(campagne);

        dto.setLibelle("Campagne modifiée");

        Campagne resultat =
                campagneService.modifierCampagne(1L, dto);

        assertEquals(
                "Campagne modifiée",
                resultat.getLibelle()
        );

        assertEquals(
                StatutCampagne.BROUILLON,
                resultat.getStatut()
        );
    }

    // Test 9 : refus de modification d'une campagne fermée.
    @Test
    void refuseModificationCampagneFermee() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.FERMEE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.modifierCampagne(1L, dto)
        );

        verify(campagneRepository, never())
                .save(any(Campagne.class));
    }

    // Test 10 : modification valide d'une campagne ouverte.
    @Test
    void modifierCampagneOuverteValide() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        when(campagneRepository.save(campagne))
                .thenReturn(campagne);

        dto.setDateFin(aujourdHui.plusDays(60));

        Campagne resultat =
                campagneService.modifierCampagne(1L, dto);

        assertEquals(
                aujourdHui.plusDays(60),
                resultat.getDateFin()
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                resultat.getStatut()
        );
    }

    // Test 11 : refus d'une période future pour une campagne ouverte.
    @Test
    void refuseModificationPeriodeCampagneOuverte() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        dto.setDateDebut(aujourdHui.plusDays(2));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.modifierCampagne(1L, dto)
        );

        verify(campagneRepository, never())
                .save(any(Campagne.class));
    }

    // =================== OUVERTURE ====================

    // Test 12 : ouverture d'une campagne valide.
    @Test
    void ouvrirCampagneValide() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(campagne));

        when(campagneRepository.save(campagne))
                .thenReturn(campagne);

        Campagne resultat =
                campagneService.ouvrirCampagne(1L);

        assertEquals(
                StatutCampagne.OUVERTE,
                resultat.getStatut()
        );
    }

    // Test 13 : fermeture automatique de l'ancienne campagne.
    @Test
    void ouvrirCampagneFermeLesAutres() {

        Campagne nouvelle = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        Campagne ancienne = creerCampagne(
                2L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(nouvelle, ancienne));

        when(campagneRepository.save(any(Campagne.class)))
                .thenAnswer(i -> i.getArgument(0));

        campagneService.ouvrirCampagne(1L);

        assertEquals(
                StatutCampagne.OUVERTE,
                nouvelle.getStatut()
        );

        assertEquals(
                StatutCampagne.FERMEE,
                ancienne.getStatut()
        );
    }

    // Test 14 : une campagne expirée ne doit fermer aucune autre.
    @Test
    void refuseCampagneExpireeSansFermerAncienne() {

        Campagne expiree = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        expiree.setDateDebut(aujourdHui.minusDays(20));
        expiree.setDateFin(aujourdHui.minusDays(1));

        Campagne active = creerCampagne(
                2L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(expiree, active));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.ouvrirCampagne(1L)
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                active.getStatut()
        );

        verify(campagneRepository, never())
                .save(any(Campagne.class));
    }

    // Test 15 : refus d'ouverture avant la date de début.
    @Test
    void refuseOuvertureCampagneFuture() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        campagne.setDateDebut(aujourdHui.plusDays(1));

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(campagne));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.ouvrirCampagne(1L)
        );
    }

    // Test 16 : refus de réouverture d'une campagne fermée.
    @Test
    void refuseReouvertureCampagneFermee() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.FERMEE
        );

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(campagne));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.ouvrirCampagne(1L)
        );
    }

    // Test 17 : ouverture répétée sans modification inutile.
    @Test
    void ouvrirCampagneDejaOuverte() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.verrouillerToutesLesCampagnes())
                .thenReturn(List.of(campagne));

        assertSame(
                campagne,
                campagneService.ouvrirCampagne(1L)
        );

        verify(campagneRepository, never())
                .save(any(Campagne.class));
    }

    // =================== FERMETURE ====================

    // Test 18 : fermeture d'une campagne ouverte.
    @Test
    void fermerCampagneOuverte() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        when(campagneRepository.save(campagne))
                .thenReturn(campagne);

        assertEquals(
                StatutCampagne.FERMEE,
                campagneService.fermerCampagne(1L).getStatut()
        );
    }

    // Test 19 : refus de fermeture d'un brouillon.
    @Test
    void refuseFermetureBrouillon() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.BROUILLON
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.fermerCampagne(1L)
        );
    }

    // Test 20 : fermeture répétée sans changement.
    @Test
    void fermerCampagneDejaFermee() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.FERMEE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        assertSame(
                campagne,
                campagneService.fermerCampagne(1L)
        );

        verify(campagneRepository, never())
                .save(any(Campagne.class));
    }

    // ================= CONSULTATION ===================

    // Test 21 : vérification du statut et des dates limites.
    @Test
    void estOuverteRespecteStatutEtPeriode() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository.findById(1L))
                .thenReturn(Optional.of(campagne));

        assertTrue(campagneService.estOuverte(1L));

        campagne.setDateDebut(aujourdHui);

        assertTrue(campagneService.estOuverte(1L));

        campagne.setDateDebut(aujourdHui.minusDays(2));
        campagne.setDateFin(aujourdHui);

        assertTrue(campagneService.estOuverte(1L));

        campagne.setDateFin(aujourdHui.minusDays(1));

        assertFalse(campagneService.estOuverte(1L));
    }

    // Test 22 : recherche de la campagne actuellement active.
    @Test
    void rechercherCampagneActive() {

        Campagne campagne = creerCampagne(
                1L, StatutCampagne.OUVERTE
        );

        when(campagneRepository
                .findFirstByStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        StatutCampagne.OUVERTE,
                        aujourdHui,
                        aujourdHui
                ))
                .thenReturn(Optional.of(campagne));

        assertEquals(
                campagne,
                campagneService.rechercherCampagneActive()
                        .orElseThrow()
        );
    }

    // Test 23 : recherche d'une campagne inexistante.
    @Test
    void campagneInexistanteDeclencheException() {

        when(campagneRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                CampagneInexistanteException.class,
                () -> campagneService.fermerCampagne(99L)
        );
    }

    // Test 24 : refus des identifiants invalides.
    @Test
    void refuseIdentifiantsInvalides() {

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.rechercherCampagne(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.rechercherCampagne(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> campagneService.rechercherCampagne(-1L)
        );

        verifyNoInteractions(campagneRepository);
    }

    // ================= DONNEES DE TEST ================

    // Construit une campagne simulée avec le statut demandé.
    private Campagne creerCampagne(
            Long id,
            StatutCampagne statut) {

        Campagne campagne = new Campagne();

        campagne.setId(id);
        campagne.setLibelle("Préinscription Sciences");
        campagne.setAnneeAcademique("2026-2027");
        campagne.setDateDebut(aujourdHui.minusDays(1));
        campagne.setDateFin(aujourdHui.plusDays(30));
        campagne.setStatut(statut);

        return campagne;
    }
}
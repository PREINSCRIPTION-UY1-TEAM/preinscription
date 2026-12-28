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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du CampagneService.
 * Mockito simule CampagneRepository : aucun accès réel à la base n'est nécessaire.
 */
@ExtendWith(MockitoExtension.class)
class CampagneServiceTest {

    // Simulation du repository injectée dans le service testé.
    @Mock
    private CampagneRepository campagneRepository;

    // Service construit automatiquement avec le repository simulé.
    @InjectMocks
    private CampagneService campagneService;

    private CampagneDTO dto;

    // Prépare un formulaire valide avant chaque méthode de test.
    @BeforeEach
    void initialiser() {
        dto = new CampagneDTO();
        dto.setLibelle("Préinscription Sciences");
        dto.setAnneeAcademique("2026-2027");
        dto.setDateDebut(LocalDate.now().minusDays(1));
        dto.setDateFin(LocalDate.now().plusDays(30));
    }

    // Vérifie qu'une campagne valide est créée avec le statut initial BROUILLON.
    @Test
    void creerCampagneValide() {
        when(campagneRepository.save(any(Campagne.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Campagne resultat = campagneService.creerCampagne(dto);

        assertNotNull(resultat);
        assertEquals("Préinscription Sciences", resultat.getLibelle());
        assertEquals("2026-2027", resultat.getAnneeAcademique());
        assertEquals(StatutCampagne.BROUILLON, resultat.getStatut());
        verify(campagneRepository).save(any(Campagne.class));
    }

    // Vérifie que la date de début ne peut pas être postérieure à la date de fin.
    @Test
    void refusePeriodeAvecDateDebutApresDateFin() {
        dto.setDateDebut(LocalDate.now().plusDays(10));
        dto.setDateFin(LocalDate.now().plusDays(5));

        assertThrows(IllegalArgumentException.class,
                () -> campagneService.creerCampagne(dto));
        verify(campagneRepository, never()).save(any(Campagne.class));
    }

    // Vérifie que les données d'une campagne existante peuvent être modifiées.
    @Test
    void modifierCampagneExistante() {
        Campagne campagne = creerCampagne("Initiale", 1L);
        when(campagneRepository.findById(1L)).thenReturn(Optional.of(campagne));
        when(campagneRepository.save(campagne)).thenReturn(campagne);

        dto.setLibelle("Campagne modifiée");
        Campagne resultat = campagneService.modifierCampagne(1L, dto);

        assertEquals("Campagne modifiée", resultat.getLibelle());
        verify(campagneRepository).save(campagne);
    }

    // Vérifie que l'ouverture d'une campagne ferme automatiquement les autres campagnes ouvertes.
    @Test
    void ouvrirCampagneFermeLesAutresCampagnesOuvertes() {
        Campagne campagne = creerCampagne("Nouvelle", 1L);
        Campagne ancienne = creerCampagne("Ancienne", 2L);
        ancienne.setStatut(StatutCampagne.OUVERTE);

        when(campagneRepository.findById(1L)).thenReturn(Optional.of(campagne));
        when(campagneRepository.findAllByStatut(StatutCampagne.OUVERTE))
                .thenReturn(List.of(ancienne));
        when(campagneRepository.save(any(Campagne.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Campagne resultat = campagneService.ouvrirCampagne(1L);

        assertEquals(StatutCampagne.OUVERTE, resultat.getStatut());
        assertEquals(StatutCampagne.FERMEE, ancienne.getStatut());
    }

    // Vérifie simultanément le statut OUVERTE et le respect de la période de validité.
    @Test
    void estOuverteRespecteStatutEtPeriode() {
        Campagne campagne = creerCampagne("Active", 1L);
        campagne.setStatut(StatutCampagne.OUVERTE);

        when(campagneRepository.findById(1L)).thenReturn(Optional.of(campagne));

        assertTrue(campagneService.estOuverte(1L));

        campagne.setDateFin(LocalDate.now().minusDays(1));
        assertFalse(campagneService.estOuverte(1L));
    }

    // Vérifie qu'une campagne inconnue produit l'exception métier attendue.
    @Test
    void campagneInexistanteDeclencheUneException() {
        when(campagneRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CampagneInexistanteException.class,
                () -> campagneService.fermerCampagne(99L));
    }

    private Campagne creerCampagne(String libelle, Long id) {
        Campagne campagne = new Campagne();
        campagne.setId(id);
        campagne.setLibelle(libelle);
        campagne.setAnneeAcademique("2026-2027");
        campagne.setDateDebut(dto.getDateDebut());
        campagne.setDateFin(dto.getDateFin());
        campagne.setStatut(StatutCampagne.BROUILLON);
        return campagne;
    }
}

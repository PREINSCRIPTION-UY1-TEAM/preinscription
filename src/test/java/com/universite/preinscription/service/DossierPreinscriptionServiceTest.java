package com.universite.preinscription.service;

import com.universite.preinscription.dto.DossierDTO;
import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.enums.StatutDossier;
import com.universite.preinscription.exception.DossierIntrouvableException;
import com.universite.preinscription.repository.DossierPreinscriptionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DossierPreinscriptionServiceTest {

    @Mock
    private DossierPreinscriptionRepository repository;

    @InjectMocks
    private DossierPreinscriptionService service;

    private DossierPreinscription creerDossier(
            Long id,
            StatutDossier statut) {

        DossierPreinscription dossier =
                new DossierPreinscription(id);

        dossier.setStatut(statut);

        return dossier;
    }

    @Test
    void doitListerLesDossiersDuCandidat() {

        DossierPreinscription dossier1 =
                creerDossier(1L, StatutDossier.BROUILLON);

        DossierPreinscription dossier2 =
                creerDossier(2L, StatutDossier.SOUMIS);

        when(repository
                .findByCandidatIdOrderByDateCreationDescIdDesc(10L))
                .thenReturn(List.of(dossier2, dossier1));

        List<DossierDTO> resultat =
                service.listerDossiersCandidat(10L);

        assertEquals(2, resultat.size());
        assertEquals(2L, resultat.get(0).id());
        assertEquals(1L, resultat.get(1).id());

        verify(repository)
                .findByCandidatIdOrderByDateCreationDescIdDesc(10L);
    }

    @Test
    void doitRetournerUneListeVideSansDossier() {

        when(repository
                .findByCandidatIdOrderByDateCreationDescIdDesc(10L))
                .thenReturn(List.of());

        List<DossierDTO> resultat =
                service.listerDossiersCandidat(10L);

        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    @Test
    void doitConsulterUnDossierPersonnel() {

        DossierPreinscription dossier =
                creerDossier(1L, StatutDossier.BROUILLON);

        when(repository.findByIdAndCandidatId(1L, 10L))
                .thenReturn(Optional.of(dossier));

        DossierDTO resultat =
                service.rechercherDossierCandidat(1L, 10L);

        assertEquals(1L, resultat.id());
        assertEquals(
                StatutDossier.BROUILLON,
                resultat.statut()
        );

        verify(repository)
                .findByIdAndCandidatId(1L, 10L);
    }

    @Test
    void doitRefuserUnDossierInexistant() {

        when(repository.findByIdAndCandidatId(999L, 10L))
                .thenReturn(Optional.empty());

        assertThrows(
                DossierIntrouvableException.class,
                () -> service.rechercherDossierCandidat(
                        999L, 10L
                )
        );
    }

    @Test
    void doitRefuserLeDossierDUnAutreCandidat() {

        when(repository.findByIdAndCandidatId(1L, 20L))
                .thenReturn(Optional.empty());

        assertThrows(
                DossierIntrouvableException.class,
                () -> service.rechercherDossierCandidat(
                        1L, 20L
                )
        );

        verify(repository)
                .findByIdAndCandidatId(1L, 20L);

        verify(repository, never()).findById(anyLong());
    }

    @Test
    void doitRefuserUnIdentifiantCandidatNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.listerDossiersCandidat(null)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnIdentifiantCandidatNul() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.listerDossiersCandidat(0L)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnIdentifiantCandidatNegatif() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.listerDossiersCandidat(-1L)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnIdentifiantDossierNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rechercherDossierCandidat(
                        null, 10L
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnIdentifiantDossierNul() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rechercherDossierCandidat(
                        0L, 10L
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnIdentifiantDossierNegatif() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rechercherDossierCandidat(
                        -1L, 10L
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitRefuserUnCandidatInvalideLorsDeLaConsultation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rechercherDossierCandidat(
                        1L, -10L
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void doitConserverLeCodeSuiviDansLeDTO() {

        DossierPreinscription dossier =
                creerDossier(1L, StatutDossier.SOUMIS);

        dossier.setCodeSuivi("PREINS-2026-ABC123");

        when(repository.findByIdAndCandidatId(1L, 10L))
                .thenReturn(Optional.of(dossier));

        DossierDTO resultat =
                service.rechercherDossierCandidat(1L, 10L);

        assertEquals(
                "PREINS-2026-ABC123",
                resultat.codeSuivi()
        );
    }

    @Test
    void doitConserverLeMotifDeRejetDansLeDTO() {

        DossierPreinscription dossier =
                creerDossier(1L, StatutDossier.REJETE);

        dossier.setMotifRejet("Document illisible.");

        when(repository.findByIdAndCandidatId(1L, 10L))
                .thenReturn(Optional.of(dossier));

        DossierDTO resultat =
                service.rechercherDossierCandidat(1L, 10L);

        assertEquals(
                StatutDossier.REJETE,
                resultat.statut()
        );

        assertEquals(
                "Document illisible.",
                resultat.motifRejet()
        );
    }
}
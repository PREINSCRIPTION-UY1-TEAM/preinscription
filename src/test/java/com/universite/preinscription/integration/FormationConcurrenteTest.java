package com.universite.preinscription.integration;

import com.universite.preinscription.dto.FormationDTO;
import com.universite.preinscription.exception.CodeFormationDejaUtiliseException;
import com.universite.preinscription.repository.FormationRepository;
import com.universite.preinscription.service.FormationService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;
import java.util.Locale;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Vérifie l'unicité des codes de formation
 * lors de deux créations concurrentes.
 */
@SpringBootTest
class FormationConcurrenteTest {

    @Autowired
    private FormationService formationService;

    @MockitoSpyBean
    private FormationRepository formationRepository;

    @Test
    @DisplayName("Deux créations concurrentes avec le même code")
    void refuserCreationsConcurrentes() throws Exception {

        String code = "TEST-" + UUID.randomUUID()
            .toString()
            .substring(0, 8)
            .toUpperCase(Locale.ROOT);

        // Vérification réelle avant la simulation.
        assertTrue(
            formationRepository.findByCode(code).isEmpty()
        );

        CyclicBarrier barriere = new CyclicBarrier(2);

        // Simulation de deux vérifications simultanées.
        // Les deux threads considèrent le code disponible.
        doAnswer(invocation -> {

            barriere.await(10, TimeUnit.SECONDS);

            return false;

        }).when(formationRepository).existsByCode(code);

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> resultat1 = executor.submit(
                () -> tenterCreation(code)
            );

            Future<Boolean> resultat2 = executor.submit(
                () -> tenterCreation(code)
            );

            boolean succes1 =
                resultat1.get(30, TimeUnit.SECONDS);

            boolean succes2 =
                resultat2.get(30, TimeUnit.SECONDS);

            int nombreSucces =
                (succes1 ? 1 : 0) +
                (succes2 ? 1 : 0);

            // Une seule création doit réussir.
            assertEquals(1, nombreSucces);

            // Vérification réelle dans la base H2.
            long nombreFormations =
                formationRepository.findAll()
                    .stream()
                    .filter(f -> code.equals(f.getCode()))
                    .count();

            assertEquals(1L, nombreFormations);

            // Les deux threads ont effectué la vérification.
            verify(formationRepository, times(2))
                .existsByCode(code);

        } finally {

            executor.shutdownNow();

            if (!executor.awaitTermination(
                    30, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                    "Les threads ne sont pas terminés."
                );
            }

            formationRepository.findByCode(code)
                .ifPresent(formationRepository::delete);
        }
    }

    private boolean tenterCreation(String code) {

        FormationDTO dto = new FormationDTO();

        dto.setCode(code);
        dto.setNom("Formation de test");
        dto.setNiveau("Licence 1");

        try {

            formationService.ajouterFormation(dto);

            return true;

        } catch (CodeFormationDejaUtiliseException exception) {

            // Le refus doit provenir de la base H2.
            assertNotNull(exception.getCause());

            return false;
        }
    }
}
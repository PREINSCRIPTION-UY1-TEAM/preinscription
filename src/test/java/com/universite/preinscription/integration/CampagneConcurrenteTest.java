package com.universite.preinscription.integration;

import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;
import com.universite.preinscription.exception.CampagneOuvertureConcurrenteException;
import com.universite.preinscription.repository.CampagneRepository;
import com.universite.preinscription.service.CampagneService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Vérifie les contraintes SQL, le verrouillage optimiste
 * et les ouvertures concurrentes des campagnes.
 *
 * Chaque appel au service ou au repository utilise
 * une véritable transaction indépendante.
 */
@SpringBootTest
class CampagneConcurrenteTest {

    @Autowired
    private CampagneRepository campagneRepository;

    @Autowired
    private CampagneService campagneService;

    private LocalDate aujourdHui;

    // Nettoie la base H2 avant chaque scénario.
    @BeforeEach
    void initialiser() {

        campagneRepository.deleteAll();

        aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Douala")
        );
    }

    // Supprime les données créées après chaque test.
    @AfterEach
    void nettoyer() {

        campagneRepository.deleteAll();
    }

    // ================= CONTRAINTES SQL =================

    /**
     * Test 1 : plusieurs campagnes en brouillon
     * peuvent coexister avec une clé d'ouverture NULL.
     */
    @Test
    void plusieursCampagnesBrouillonSontAutorisees() {

        creerCampagne(
                "Campagne A",
                StatutCampagne.BROUILLON
        );

        creerCampagne(
                "Campagne B",
                StatutCampagne.BROUILLON
        );

        creerCampagne(
                "Campagne C",
                StatutCampagne.BROUILLON
        );

        assertEquals(
                3L,
                campagneRepository.countByStatut(
                        StatutCampagne.BROUILLON
                )
        );

        assertEquals(
                0L,
                campagneRepository.countByStatut(
                        StatutCampagne.OUVERTE
                )
        );
    }

    /**
     * Test 2 : la base refuse directement deux campagnes
     * ouvertes, même sans passer par le service métier.
     */
    @Test
    void baseRefuseDeuxCampagnesOuvertes() {

        Campagne premiere = creerCampagne(
                "Première campagne",
                StatutCampagne.OUVERTE
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> creerCampagne(
                        "Deuxième campagne",
                        StatutCampagne.OUVERTE
                )
        );

        assertEquals(1L, campagneRepository.count());

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(premiere.getId())
                        .orElseThrow()
                        .getStatut()
        );
    }

    /**
     * Test 3 : fermer une campagne libère sa clé unique
     * et permet d'en ouvrir une autre.
     */
    @Test
    void fermetureLibereCleOuverture() {

        Campagne premiere = creerCampagne(
                "Première campagne",
                StatutCampagne.OUVERTE
        );

        campagneService.fermerCampagne(premiere.getId());

        Campagne seconde = creerCampagne(
                "Deuxième campagne",
                StatutCampagne.OUVERTE
        );

        assertEquals(
                StatutCampagne.FERMEE,
                campagneRepository.findById(premiere.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(seconde.getId())
                        .orElseThrow()
                        .getStatut()
        );

        verifierUneSeuleCampagneOuverte();
    }

    /**
     * Test 4 : le remplacement fonctionne indépendamment
     * de l'ordre des identifiants des campagnes.
     */
    @Test
    void remplacementRespecteOrdreDesEcrituresSql() {

        Campagne ancienne = creerCampagne(
                "Ancienne campagne",
                StatutCampagne.BROUILLON
        );

        Campagne recente = creerCampagne(
                "Campagne récente",
                StatutCampagne.OUVERTE
        );

        // Ouvre une campagne ayant un identifiant inférieur.
        campagneService.ouvrirCampagne(ancienne.getId());

        assertEquals(
                StatutCampagne.FERMEE,
                campagneRepository.findById(recente.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(ancienne.getId())
                        .orElseThrow()
                        .getStatut()
        );

        verifierUneSeuleCampagneOuverte();

        Campagne nouvelle = creerCampagne(
                "Nouvelle campagne",
                StatutCampagne.BROUILLON
        );

        // Ouvre maintenant une campagne d'identifiant supérieur.
        campagneService.ouvrirCampagne(nouvelle.getId());

        assertEquals(
                StatutCampagne.FERMEE,
                campagneRepository.findById(ancienne.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(nouvelle.getId())
                        .orElseThrow()
                        .getStatut()
        );

        verifierUneSeuleCampagneOuverte();
    }

    // ================= VERROUILLAGE OPTIMISTE =================

    /**
     * Test 5 : la version JPA augmente après
     * une modification effectivement enregistrée.
     */
    @Test
    void modificationIncrementeVersion() {

        Campagne campagne = creerCampagne(
                "Campagne initiale",
                StatutCampagne.BROUILLON
        );

        Long versionInitiale = campagne.getVersion();

        assertNotNull(versionInitiale);

        campagne.setLibelle("Campagne modifiée");

        Campagne modifiee =
                campagneRepository.saveAndFlush(campagne);

        assertEquals(
                versionInitiale + 1L,
                modifiee.getVersion().longValue()
        );

        assertEquals(
                "Campagne modifiée",
                modifiee.getLibelle()
        );
    }

    /**
     * Test 6 : deux lectures indépendantes de la même
     * campagne ne peuvent pas écraser leurs modifications.
     */
    @Test
    void modificationObsoleteEstRefusee() {

        Campagne campagne = creerCampagne(
                "Campagne initiale",
                StatutCampagne.BROUILLON
        );

        // Simule deux administrateurs lisant la même version.
        Campagne copieAdmin1 =
                campagneRepository.findById(campagne.getId())
                        .orElseThrow();

        Campagne copieAdmin2 =
                campagneRepository.findById(campagne.getId())
                        .orElseThrow();

        assertEquals(
                copieAdmin1.getVersion(),
                copieAdmin2.getVersion()
        );

        // Le premier administrateur enregistre sa modification.
        copieAdmin1.setLibelle("Modification administrateur 1");

        campagneRepository.saveAndFlush(copieAdmin1);

        // Le second tente d'enregistrer une ancienne version.
        copieAdmin2.setLibelle("Modification administrateur 2");

        assertThrows(
                OptimisticLockingFailureException.class,
                () -> campagneRepository.saveAndFlush(copieAdmin2)
        );

        Campagne resultat =
                campagneRepository.findById(campagne.getId())
                        .orElseThrow();

        // La première modification doit être conservée.
        assertEquals(
                "Modification administrateur 1",
                resultat.getLibelle()
        );
    }

    // ================= CONCURRENCE REELLE =================

    /**
     * Test 7 : deux threads tentent d'ouvrir
     * deux campagnes différentes au même moment.
     */
    @Test
    void ouverturesSimultaneesConserventUnicite()
            throws Exception {

        Campagne premiere = creerCampagne(
                "Campagne concurrente A",
                StatutCampagne.BROUILLON
        );

        Campagne seconde = creerCampagne(
                "Campagne concurrente B",
                StatutCampagne.BROUILLON
        );

        // Synchronise le départ des deux opérations.
        CyclicBarrier barriere = new CyclicBarrier(2);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> resultat1 = executor.submit(
                    () -> tenterOuverture(
                            premiere.getId(),
                            barriere
                    )
            );

            Future<Boolean> resultat2 = executor.submit(
                    () -> tenterOuverture(
                            seconde.getId(),
                            barriere
                    )
            );

            // Attend la fin des deux transactions.
            boolean succes1 =
                    resultat1.get(30, TimeUnit.SECONDS);

            boolean succes2 =
                    resultat2.get(30, TimeUnit.SECONDS);

            // Au moins une ouverture doit réussir.
            assertTrue(
                    succes1 || succes2,
                    "Au moins une campagne doit être ouverte."
            );

            // Il ne doit jamais rester deux campagnes ouvertes.
            verifierUneSeuleCampagneOuverte();

            assertEquals(2L, campagneRepository.count());

            Campagne resultatA =
                    campagneRepository.findById(premiere.getId())
                            .orElseThrow();

            Campagne resultatB =
                    campagneRepository.findById(seconde.getId())
                            .orElseThrow();

            // Si les deux opérations réussissent successivement,
            // la dernière ferme automatiquement la précédente.
            if (succes1 && succes2) {

                assertEquals(
                        1L,
                        campagneRepository.countByStatut(
                                StatutCampagne.FERMEE
                        )
                );
            }

            assertTrue(
                    resultatA.getStatut() == StatutCampagne.OUVERTE
                            || resultatB.getStatut()
                            == StatutCampagne.OUVERTE
            );

        } finally {

            // Libère les ressources même en cas d'échec du test.
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            30,
                            TimeUnit.SECONDS
                    )
            );
        }
    }

    /**
     * Test 8 : une tentative d'ouverture invalide
     * ne doit pas fermer la campagne actuellement active.
     */
    @Test
    void ouvertureInvalidePreserveCampagneActive() {

        Campagne active = creerCampagne(
                "Campagne active",
                StatutCampagne.OUVERTE
        );

        Campagne expiree = new Campagne();

        expiree.setLibelle("Campagne expirée");
        expiree.setAnneeAcademique("2026-2027");
        expiree.setDateDebut(aujourdHui.minusDays(30));
        expiree.setDateFin(aujourdHui.minusDays(1));
        expiree.setStatut(StatutCampagne.BROUILLON);

        Campagne campagneExpiree =
                campagneRepository.saveAndFlush(expiree);

        assertThrows(
                IllegalStateException.class,
                () -> campagneService.ouvrirCampagne(
                        campagneExpiree.getId()
                )
        );

        assertEquals(
                StatutCampagne.OUVERTE,
                campagneRepository.findById(active.getId())
                        .orElseThrow()
                        .getStatut()
        );

        assertEquals(
                StatutCampagne.BROUILLON,
                campagneRepository.findById(campagneExpiree.getId())
                        .orElseThrow()
                        .getStatut()
        );

        verifierUneSeuleCampagneOuverte();
    }

    // ================= METHODES UTILITAIRES =================

    // Lance une ouverture dans un thread indépendant.
    private boolean tenterOuverture(
            Long id,
            CyclicBarrier barriere) throws Exception {

        barriere.await(10, TimeUnit.SECONDS);

        try {

            campagneService.ouvrirCampagne(id);

            return true;

        } catch (
                CampagneOuvertureConcurrenteException
                | OptimisticLockingFailureException
                | PessimisticLockingFailureException exception) {

            // Un conflit concurrent contrôlé est acceptable.
            return false;
        }
    }

    // Vérifie l'unicité du statut OUVERTE dans la base.
    private void verifierUneSeuleCampagneOuverte() {

        assertEquals(
                1L,
                campagneRepository.countByStatut(
                        StatutCampagne.OUVERTE
                )
        );
    }

    // Crée une campagne valide dans une transaction indépendante.
    private Campagne creerCampagne(
            String libelle,
            StatutCampagne statut) {

        Campagne campagne = new Campagne();

        campagne.setLibelle(libelle);
        campagne.setAnneeAcademique("2026-2027");
        campagne.setDateDebut(aujourdHui.minusDays(1));
        campagne.setDateFin(aujourdHui.plusDays(30));
        campagne.setStatut(statut);

        return campagneRepository.saveAndFlush(campagne);
    }
}
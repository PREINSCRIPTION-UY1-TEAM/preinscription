package com.universite.preinscription.integration;

import com.universite.preinscription.entity.DossierPreinscription;
import com.universite.preinscription.entity.Utilisateur;
import com.universite.preinscription.enums.Role;
import com.universite.preinscription.enums.StatutDossier;
import com.universite.preinscription.repository.DossierPreinscriptionRepository;
import com.universite.preinscription.repository.UtilisateurRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DossierConcurrenteTest {

    @Autowired
    private DossierPreinscriptionRepository dossierRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Utilisateur candidat;

    @BeforeEach
    void preparerDonnees() {

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom("Candidat");
        utilisateur.setPrenom("Test");

        utilisateur.setEmail(
                UUID.randomUUID() + "@example.com"
        );

        utilisateur.setTelephone("699123456");

        utilisateur.setMotDePasse(
                passwordEncoder.encode("Test@123456")
        );

        utilisateur.setRole(Role.CANDIDAT);
        utilisateur.setActif(true);

        candidat = utilisateurRepository
                .saveAndFlush(utilisateur);
    }

    @AfterEach
    void nettoyerDonnees() {

        if (candidat != null) {

            dossierRepository.deleteAll(
                    dossierRepository
                            .findByCandidatIdOrderByDateCreationDescIdDesc(
                                    candidat.getId()
                            )
            );

            utilisateurRepository.deleteById(
                    candidat.getId()
            );
        }
    }

    private DossierPreinscription creerDossier(
            String codeSuivi) {

        DossierPreinscription dossier =
                new DossierPreinscription();

        dossier.setCandidat(candidat);
        dossier.setStatut(StatutDossier.BROUILLON);
        dossier.setCodeSuivi(codeSuivi);

        return dossierRepository.saveAndFlush(dossier);
    }

    @Test
    void doitInitialiserLaVersionDuDossier() {

        DossierPreinscription dossier =
                creerDossier(null);

        assertNotNull(dossier.getVersion());
        assertEquals(0L, dossier.getVersion());
    }

    @Test
    void doitIncrementerLaVersionApresModification() {

        DossierPreinscription dossier =
                creerDossier(null);

        Long versionInitiale = dossier.getVersion();

        dossier.setStatut(StatutDossier.SOUMIS);

        DossierPreinscription dossierModifie =
                dossierRepository.saveAndFlush(dossier);

        assertEquals(
                versionInitiale + 1,
                dossierModifie.getVersion()
        );
    }

    @Test
    void doitRefuserUneModificationObsolete() {

        DossierPreinscription dossier =
                creerDossier(null);

        Long id = dossier.getId();

        DossierPreinscription copie1 =
                dossierRepository.findById(id)
                        .orElseThrow();

        DossierPreinscription copie2 =
                dossierRepository.findById(id)
                        .orElseThrow();

        assertEquals(
                copie1.getVersion(),
                copie2.getVersion()
        );

        copie1.setStatut(StatutDossier.VALIDE);

        dossierRepository.saveAndFlush(copie1);

        copie2.setStatut(StatutDossier.REJETE);

        copie2.setMotifRejet(
                "Tentative de modification obsolete."
        );

        assertThrows(
                OptimisticLockingFailureException.class,
                () -> dossierRepository.saveAndFlush(copie2)
        );

        DossierPreinscription dossierFinal =
                dossierRepository.findById(id)
                        .orElseThrow();

        assertEquals(
                StatutDossier.VALIDE,
                dossierFinal.getStatut()
        );

        assertNull(dossierFinal.getMotifRejet());
    }

    @Test
    void doitRefuserDeuxCodesSuiviIdentiques() {

        String codeSuivi =
                "PREINS-" + UUID.randomUUID();

        creerDossier(codeSuivi);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> creerDossier(codeSuivi)
        );

        assertEquals(
                1,
                dossierRepository
                        .findByCandidatIdOrderByDateCreationDescIdDesc(
                                candidat.getId()
                        )
                        .size()
        );
    }

    @Test
    void doitAutoriserPlusieursDossiersSansCodeSuivi() {

        creerDossier(null);
        creerDossier(null);

        assertEquals(
                2,
                dossierRepository
                        .findByCandidatIdOrderByDateCreationDescIdDesc(
                                candidat.getId()
                        )
                        .size()
        );
    }

    @Test
    void doitInitialiserLesDatesDuDossier() {

        DossierPreinscription dossier =
                creerDossier(null);

        assertNotNull(dossier.getDateCreation());
        assertNotNull(dossier.getDateModification());

        assertEquals(
                dossier.getDateCreation(),
                dossier.getDateModification()
        );

        assertNull(dossier.getDateSoumission());
    }

    @Test
    void doitPreserverLaDateDeCreation() {

        DossierPreinscription dossier =
                creerDossier(null);

        Long id = dossier.getId();

        DossierPreinscription avant =
                dossierRepository.findById(id)
                        .orElseThrow();

        var dateCreation = avant.getDateCreation();

        avant.setStatut(StatutDossier.SOUMIS);

        dossierRepository.saveAndFlush(avant);

        DossierPreinscription apres =
                dossierRepository.findById(id)
                        .orElseThrow();

        assertEquals(
                dateCreation,
                apres.getDateCreation()
        );

        assertFalse(
                apres.getDateModification()
                        .isBefore(dateCreation)
        );
    }
}
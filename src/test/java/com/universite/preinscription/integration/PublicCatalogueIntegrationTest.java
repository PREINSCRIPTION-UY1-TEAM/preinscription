
package com.universite.preinscription.integration;

import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.enums.StatutCampagne;
import com.universite.preinscription.repository.CampagneRepository;
import com.universite.preinscription.repository.FormationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PublicCatalogueIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private CampagneRepository campagneRepository;

    // Utilise le même fuseau horaire que le module B1.
    private static final ZoneId ZONE_CAMEROUN =
            ZoneId.of("Africa/Douala");

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");


    // ==================== PREPARATION ====================

    @BeforeEach
    void preparerDonnees() {

        // Nettoyage des données dans la transaction de test.
        campagneRepository.deleteAll();
        formationRepository.deleteAll();

        campagneRepository.flush();
        formationRepository.flush();

        // Trois formations actives de niveaux différents.
        creerFormation(
                "INFO-L1", "Informatique", "Licence 1", true
        );

        creerFormation(
                "MATH-L1", "Mathématiques", "Licence 1", true
        );

        creerFormation(
                "PHY-L2", "Physique", "Licence 2", true
        );

        // Formation désactivée : elle doit rester invisible.
        creerFormation(
                "CHIM-L1", "Chimie", "Licence 1", false
        );
    }


    // ==================== TESTS B2 ====================

    @Test
    void doitAfficherLeCatalogueSansAuthentification()
            throws Exception {

        mockMvc.perform(get("/formations"))

                .andExpect(status().isOk())

                .andExpect(view().name("public/formations"))

                .andExpect(model().attribute(
                        "nombreFormations", 3
                ))

                .andExpect(model().attribute(
                        "nombreResultats", 3
                ));
    }


    @Test
    void doitAfficherUniquementLesFormationsActives()
            throws Exception {

        mockMvc.perform(get("/formations"))

                .andExpect(status().isOk())

                .andExpect(content().string(
                        containsString("Informatique")
                ))

                .andExpect(content().string(
                        containsString("Mathématiques")
                ))

                .andExpect(content().string(
                        containsString("Physique")
                ))

                .andExpect(content().string(
                        not(containsString("CHIM-L1"))
                ));
    }


    @Test
    void doitRechercherUneFormationParNom()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "informatique"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 1
                ))

                .andExpect(model().attribute(
                        "formations",
                        contains(hasProperty(
                                "code", is("INFO-L1")
                        ))
                ));
    }


    @Test
    void doitRechercherUneFormationParCode()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "PHY-L2"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 1
                ))

                .andExpect(model().attribute(
                        "formations",
                        contains(hasProperty(
                                "nom", is("Physique")
                        ))
                ));
    }


    @Test
    void doitIgnorerLesAccents()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "mathematiques"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 1
                ))

                .andExpect(model().attribute(
                        "formations",
                        contains(hasProperty(
                                "code", is("MATH-L1")
                        ))
                ));
    }


    @Test
    void doitIgnorerLesMajusculesEtEspaces()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "  INFORMATIQUE  "))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 1
                ));
    }


    @Test
    void doitFiltrerLesFormationsParNiveau()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("niveau", "Licence 1"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 2
                ))

                .andExpect(model().attribute(
                        "formations",
                        everyItem(hasProperty(
                                "niveau", is("Licence 1")
                        ))
                ));
    }


    @Test
    void doitCombinerRechercheEtNiveau()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "physique")
                        .param("niveau", "Licence 2"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 1
                ))

                .andExpect(model().attribute(
                        "formations",
                        contains(hasProperty(
                                "code", is("PHY-L2")
                        ))
                ));
    }


    @Test
    void doitRespecterSimultanementLesDeuxCriteres()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "physique")
                        .param("niveau", "Licence 1"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 0
                ));
    }


    @Test
    void doitExtraireLesNiveauxSansDoublons()
            throws Exception {

        mockMvc.perform(get("/formations"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "niveaux",
                        contains("Licence 1", "Licence 2")
                ));
    }


    @Test
    void doitTrierLesFormationsParNom()
            throws Exception {

        mockMvc.perform(get("/formations"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "formations",
                        contains(
                                hasProperty(
                                        "nom", is("Informatique")
                                ),
                                hasProperty(
                                        "nom", is("Mathématiques")
                                ),
                                hasProperty(
                                        "nom", is("Physique")
                                )
                        )
                ));
    }


    @Test
    void doitAfficherUnMessageSansResultat()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "zzzzzz"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 0
                ))

                .andExpect(model().attribute(
                        "filtresActifs", true
                ))

                .andExpect(content().string(
                        containsString("Aucune formation trouvée")
                ));
    }


    @Test
    void doitExclureUneFormationInactiveDeLaRecherche()
            throws Exception {

        mockMvc.perform(get("/formations")
                        .param("recherche", "CHIM-L1"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreResultats", 0
                ));
    }


    @Test
    void doitGererUnCatalogueVide()
            throws Exception {

        // Désactive toutes les formations existantes.
        formationRepository.findAll().forEach(formation -> {

            formation.setActif(false);

            formationRepository.save(formation);
        });

        formationRepository.flush();

        mockMvc.perform(get("/formations"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreFormations", 0
                ))

                .andExpect(model().attribute(
                        "nombreResultats", 0
                ))

                .andExpect(content().string(
                        containsString("Aucune formation disponible")
                ));
    }


    // ==================== TESTS ACCUEIL B2 ====================

    @Test
    void doitAfficherLesFormationsActivesSurAccueil()
            throws Exception {

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreFormations", 3
                ))

                .andExpect(model().attribute(
                        "formationsApercu", hasSize(3)
                ))

                .andExpect(content().string(
                        containsString("Mathématiques")
                ))

                .andExpect(content().string(
                        not(containsString("Chimie"))
                ));
    }


    @Test
    void doitLimiterApercuAccueilACinqFormations()
            throws Exception {

        creerFormation(
                "BIO-L1", "Biologie", "Licence 1", true
        );

        creerFormation(
                "GEO-L1", "Géologie", "Licence 1", true
        );

        creerFormation(
                "STAT-L1", "Statistiques", "Licence 1", true
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "nombreFormations", 6
                ))

                .andExpect(model().attribute(
                        "formationsApercu", hasSize(5)
                ));
    }


    // ==================== TESTS B1 ====================

    @Test
    void doitAfficherAbsenceDeCampagneActive()
            throws Exception {

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", false
                ))

                .andExpect(content().string(
                        containsString("Aucune campagne active")
                ));
    }


    @Test
    void doitAfficherUneCampagneOuverte()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        creerCampagne(
                StatutCampagne.OUVERTE,
                aujourdHui.minusDays(5),
                aujourdHui.plusDays(10)
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", true
                ))

                .andExpect(content().string(
                        containsString("Préinscriptions ouvertes")
                ))

                .andExpect(content().string(
                        containsString("Campagne de test")
                ));
    }


    @Test
    void doitAfficherLesDatesReellesDeLaCampagne()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        LocalDate debut = aujourdHui.minusDays(3);
        LocalDate fin = aujourdHui.plusDays(15);

        Campagne campagne = creerCampagne(
                StatutCampagne.OUVERTE, debut, fin
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(content().string(
                        containsString(debut.format(FORMAT_DATE))
                ))

                .andExpect(content().string(
                        containsString(fin.format(FORMAT_DATE))
                ))

                .andExpect(content().string(
                        containsString(campagne.getAnneeAcademique())
                ));
    }


    @Test
    void neDoitPasAfficherUneCampagneBrouillon()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        creerCampagne(
                StatutCampagne.BROUILLON,
                aujourdHui.minusDays(2),
                aujourdHui.plusDays(10)
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", false
                ));
    }


    @Test
    void neDoitPasAfficherUneCampagneFermee()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        creerCampagne(
                StatutCampagne.FERMEE,
                aujourdHui.minusDays(10),
                aujourdHui.plusDays(5)
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", false
                ));
    }


    @Test
    void neDoitPasAfficherUneCampagneExpiree()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        creerCampagne(
                StatutCampagne.OUVERTE,
                aujourdHui.minusDays(20),
                aujourdHui.minusDays(1)
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", false
                ));
    }


    @Test
    void neDoitPasAfficherUneCampagneFuture()
            throws Exception {

        LocalDate aujourdHui =
                LocalDate.now(ZONE_CAMEROUN);

        creerCampagne(
                StatutCampagne.OUVERTE,
                aujourdHui.plusDays(1),
                aujourdHui.plusDays(20)
        );

        mockMvc.perform(get("/"))

                .andExpect(status().isOk())

                .andExpect(model().attribute(
                        "campagneOuverte", false
                ));
    }


    // ==================== RESSOURCES ET SECURITE ====================

    @Test
    void doitRendreLeCssCatalogueAccessible()
            throws Exception {

        mockMvc.perform(get("/css/catalogue.css"))

                .andExpect(status().isOk())

                .andExpect(content().string(
                        containsString(".catalogue-table")
                ));
    }


    @Test
    void neDoitPasExposerApiFormationsAuxAnonymes()
            throws Exception {

        mockMvc.perform(get("/api/formations"))

                .andExpect(status().isUnauthorized());
    }


    @Test
    void neDoitPasExposerCampagnesAdminAuxAnonymes()
            throws Exception {

        mockMvc.perform(get("/admin/campagnes"))

                .andExpect(status().isUnauthorized());
    }


    // ==================== METHODES UTILITAIRES ====================

    /**
     * Enregistre une formation dans la vraie base H2.
     */
    private Formation creerFormation(
            String code,
            String nom,
            String niveau,
            boolean actif) {

        Formation formation = new Formation();

        formation.setCode(code);
        formation.setNom(nom);
        formation.setNiveau(niveau);
        formation.setActif(actif);

        return formationRepository.saveAndFlush(formation);
    }


    /**
     * Enregistre une campagne avec les dates et
     * le statut nécessaires au scénario de test.
     */
    private Campagne creerCampagne(
            StatutCampagne statut,
            LocalDate debut,
            LocalDate fin) {

        Campagne campagne = new Campagne();

        int annee = debut.getYear();

        campagne.setLibelle("Campagne de test");

        campagne.setAnneeAcademique(
                annee + "-" + (annee + 1)
        );

        campagne.setDateDebut(debut);
        campagne.setDateFin(fin);
        campagne.setStatut(statut);

        return campagneRepository.saveAndFlush(campagne);
    }
}

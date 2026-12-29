package com.universite.preinscription.config;

import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.repository.FormationRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@Profile("demo")
public class FormationDataInitializer {

    private static final Logger logger =
            LoggerFactory.getLogger(FormationDataInitializer.class);

    @Bean
    CommandLineRunner initialiserFormations(
            FormationRepository formationRepository) {

        return args -> {

            creerSiAbsente(formationRepository,
                    "INFO-L1", "Informatique", "Licence 1");

            creerSiAbsente(formationRepository,
                    "MATH-L1", "Mathématiques", "Licence 1");

            creerSiAbsente(formationRepository,
                    "PHY-L1", "Physique", "Licence 1");

            creerSiAbsente(formationRepository,
                    "CHIM-L1", "Chimie", "Licence 1");

            creerSiAbsente(formationRepository,
                    "BIO-L1", "Biologie", "Licence 1");

            logger.info(
                "Initialisation des formations de démonstration terminée."
            );
        };
    }

    private void creerSiAbsente(
            FormationRepository repository,
            String code,
            String nom,
            String niveau) {

        if (!repository.existsByCode(code)) {

            Formation formation = new Formation();

            formation.setCode(code);
            formation.setNom(nom);
            formation.setNiveau(niveau);
            formation.setActif(true);

            repository.save(formation);
        }
    }
}
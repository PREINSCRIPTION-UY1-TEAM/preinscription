package com.universite.preinscription.config;

import com.universite.preinscription.entity.Formation;
import com.universite.preinscription.repository.FormationRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FormationDataInitializer {

    @Bean
    CommandLineRunner initialiserFormations(
            FormationRepository formationRepository) {

        return args -> {

            if (!formationRepository.existsByCode("INFO-L1")) {
                Formation formation = new Formation();
                formation.setCode("INFO-L1");
                formation.setNom("Informatique");
                formation.setNiveau("Licence 1");
                formation.setActif(true);

                formationRepository.save(formation);
            }

            if (!formationRepository.existsByCode("MATH-L1")) {
                Formation formation = new Formation();
                formation.setCode("MATH-L1");
                formation.setNom("Mathématiques");
                formation.setNiveau("Licence 1");
                formation.setActif(true);

                formationRepository.save(formation);
            }

            if (!formationRepository.existsByCode("PHY-L1")) {
                Formation formation = new Formation();
                formation.setCode("PHY-L1");
                formation.setNom("Physique");
                formation.setNiveau("Licence 1");
                formation.setActif(true);

                formationRepository.save(formation);
            }

            if (!formationRepository.existsByCode("CHIM-L1")) {
                Formation formation = new Formation();
                formation.setCode("CHIM-L1");
                formation.setNom("Chimie");
                formation.setNiveau("Licence 1");
                formation.setActif(true);

                formationRepository.save(formation);
            }

            if (!formationRepository.existsByCode("BIO-L1")) {
                Formation formation = new Formation();
                formation.setCode("BIO-L1");
                formation.setNom("Biologie");
                formation.setNiveau("Licence 1");
                formation.setActif(true);

                formationRepository.save(formation);
            }
            System.out.println(
                "Les formations de démonstration ont été initialisées."
            );
        };
    }
}
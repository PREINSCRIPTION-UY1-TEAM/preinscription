package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour accéder aux campagnes enregistrées.
 * Les méthodes sont principalement traduites automatiquement en requêtes JPQL.
 */
@Repository
public interface CampagneRepository extends JpaRepository<Campagne, Long> {

    /**
     * Recherche une campagne ouverte dont la période contient aujourd'hui.
     * La date du début doit être inférieure ou égale à aujourd'hui, tandis que
     * la date de fin doit être supérieure ou égale à aujourd'hui.
     */
    Optional<Campagne> findFirstByStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            StatutCampagne statut,
            java.time.LocalDate dateDebut,
            java.time.LocalDate dateFin
    );

    // Recherche une première campagne ayant exactement le statut demandé.
    Optional<Campagne> findFirstByStatut(StatutCampagne statut);

    // Liste toutes les campagnes ayant exactement le statut demandé.
    List<Campagne> findAllByStatut(StatutCampagne statut);
}

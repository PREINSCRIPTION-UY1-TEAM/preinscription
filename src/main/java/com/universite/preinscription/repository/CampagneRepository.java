package com.universite.preinscription.repository;

import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository chargé de la recherche, de la persistance
 * et du verrouillage des campagnes de préinscription.
 */
@Repository
public interface CampagneRepository
        extends JpaRepository<Campagne, Long> {

    // Recherche une campagne ouverte et valide à la date indiquée.
    Optional<Campagne>
    findFirstByStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            StatutCampagne statut,
            LocalDate dateDebut,
            LocalDate dateFin
    );

    // Recherche une campagne selon son statut.
    Optional<Campagne> findFirstByStatut(
            StatutCampagne statut
    );

    // Récupère toutes les campagnes ayant le statut demandé.
    List<Campagne> findAllByStatut(
            StatutCampagne statut
    );

    // Classe les campagnes de la plus récente à la plus ancienne.
    List<Campagne> findAllByOrderByDateDebutDescIdDesc();

    // Compte les campagnes selon leur statut.
    long countByStatut(
            StatutCampagne statut
    );

    /**
     * Verrouille les campagnes existantes pendant une transaction.
     * L'ordre des identifiants rend l'acquisition des verrous
     * plus prévisible lors des opérations concurrentes.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Campagne c ORDER BY c.id ASC")
    List<Campagne> verrouillerToutesLesCampagnes();
}
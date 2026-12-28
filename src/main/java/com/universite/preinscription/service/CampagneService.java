package com.universite.preinscription.service;

import com.universite.preinscription.dto.CampagneDTO;
import com.universite.preinscription.entity.Campagne;
import com.universite.preinscription.enums.StatutCampagne;
import com.universite.preinscription.exception.CampagneInexistanteException;
import com.universite.preinscription.repository.CampagneRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service métier responsable de la gestion du cycle de vie des campagnes.
 * Il centralise les validations, les changements de statut et les opérations
 * de lecture afin que les contrôleurs restent simples.
 */
@Service
@Validated
public class CampagneService {

    // Dépendance injectée par Spring pour accéder à la base de données.
    private final CampagneRepository campagneRepository;

    public CampagneService(CampagneRepository campagneRepository) {
        this.campagneRepository = campagneRepository;
    }

    // Création : la campagne commence toujours en état BROUILLON.
    @Transactional
    public Campagne creerCampagne(@NotNull @Valid CampagneDTO dto) {
        validerPeriode(dto.getDateDebut(), dto.getDateFin());

        Campagne campagne = new Campagne();
        mettreAJourCampagne(campagne, dto);
        campagne.setStatut(StatutCampagne.BROUILLON);
        return campagneRepository.save(campagne);
    }

    // Modification : les données existantes sont mises à jour après validation.
    @Transactional
    public Campagne modifierCampagne(Long id, @NotNull @Valid CampagneDTO dto) {
        validerPeriode(dto.getDateDebut(), dto.getDateFin());

        Campagne campagne = rechercherParId(id);
        mettreAJourCampagne(campagne, dto);
        return campagneRepository.save(campagne);
    }

    // Lecture : transaction en lecture seule pour obtenir toutes les campagnes.
    @Transactional(readOnly = true)
    public List<Campagne> listerCampagnes() {
        return campagneRepository.findAll();
    }

    // Lecture : recherche une campagne ouverte et valide à la date du jour.
    @Transactional(readOnly = true)
    public Optional<Campagne> rechercherCampagneActive() {
        LocalDate aujourdHui = LocalDate.now();
        return campagneRepository.findFirstByStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                StatutCampagne.OUVERTE,
                aujourdHui,
                aujourdHui
        );
    }

    // Ouverture : une seule campagne ouverte est autorisée à la fois.
    @Transactional
    public Campagne ouvrirCampagne(Long id) {
        Campagne campagne = rechercherParId(id);

        for (Campagne autre : campagneRepository.findAllByStatut(StatutCampagne.OUVERTE)) {
            if (!autre.getId().equals(campagne.getId())) {
                autre.setStatut(StatutCampagne.FERMEE);
                campagneRepository.save(autre);
            }
        }

        campagne.setStatut(StatutCampagne.OUVERTE);
        return campagneRepository.save(campagne);
    }

    // Fermeture : la campagne ne peut plus être active après ce changement.
    @Transactional
    public Campagne fermerCampagne(Long id) {
        Campagne campagne = rechercherParId(id);
        campagne.setStatut(StatutCampagne.FERMEE);
        return campagneRepository.save(campagne);
    }

    // Contrôle combiné : statut OUVERTE + date du jour comprise dans la période.
    @Transactional(readOnly = true)
    public boolean estOuverte(Long id) {
        Campagne campagne = rechercherParId(id);
        LocalDate aujourdHui = LocalDate.now();

        return campagne.getStatut() == StatutCampagne.OUVERTE
                && !aujourdHui.isBefore(campagne.getDateDebut())
                && !aujourdHui.isAfter(campagne.getDateFin());
    }

    // Recherche et exception métier lorsqu'aucune campagne ne possède cet identifiant.
    private Campagne rechercherParId(Long id) {
        return campagneRepository.findById(id)
                .orElseThrow(() -> new CampagneInexistanteException(
                        "Campagne inexistante avec l'identifiant " + id));
    }

    // Copie les valeurs du formulaire dans l'entité JPA après suppression des espaces.
    private void mettreAJourCampagne(Campagne campagne, CampagneDTO dto) {
        campagne.setLibelle(dto.getLibelle().strip());
        campagne.setAnneeAcademique(dto.getAnneeAcademique().strip());
        campagne.setDateDebut(dto.getDateDebut());
        campagne.setDateFin(dto.getDateFin());
    }

    // Règle métier : les deux dates sont obligatoires et la date de fin est ultérieure.
    private void validerPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (!dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de début doit précéder la date de fin.");
        }
    }
}

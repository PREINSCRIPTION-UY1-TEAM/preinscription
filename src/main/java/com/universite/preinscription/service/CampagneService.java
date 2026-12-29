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
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Centralise les règles métier et le cycle de vie
 * des campagnes de préinscription.
 */
@Service
@Validated
public class CampagneService {

    // Fuseau horaire de l'université de Yaoundé I.
    private static final ZoneId ZONE_UNIVERSITE =
            ZoneId.of("Africa/Douala");

    private final CampagneRepository campagneRepository;

    public CampagneService(
            CampagneRepository campagneRepository) {

        this.campagneRepository = campagneRepository;
    }

    // ==================== CREATION ====================

    /**
     * Crée une campagne après validation des données.
     * Toute nouvelle campagne commence en BROUILLON.
     */
    @Transactional
    public Campagne creerCampagne(
            @NotNull @Valid CampagneDTO dto) {

        validerDonnees(dto);

        Campagne campagne = new Campagne();

        mettreAJourCampagne(campagne, dto);

        campagne.setStatut(StatutCampagne.BROUILLON);

        return campagneRepository.save(campagne);
    }

    // ================== MODIFICATION ==================

    /**
     * Modifie une campagne sans changer son statut.
     * Une campagne fermée ne peut plus être modifiée.
     */
    @Transactional
    public Campagne modifierCampagne(
            Long id,
            @NotNull @Valid CampagneDTO dto) {

        validerDonnees(dto);

        Campagne campagne = rechercherParId(id);

        if (campagne.getStatut() == StatutCampagne.FERMEE) {

            throw new IllegalStateException(
                    "Une campagne fermée ne peut plus être modifiée."
            );
        }

        // Une campagne ouverte doit conserver une période valide.
        if (campagne.getStatut() == StatutCampagne.OUVERTE
                && !estDansPeriode(
                        dto.getDateDebut(),
                        dto.getDateFin())) {

            throw new IllegalStateException(
                    "La période d'une campagne ouverte doit inclure la date du jour."
            );
        }

        mettreAJourCampagne(campagne, dto);

        return campagneRepository.save(campagne);
    }

    // ================= CONSULTATION ===================

    /**
     * Retourne les campagnes classées de la plus
     * récente à la plus ancienne.
     */
    @Transactional(readOnly = true)
    public List<Campagne> listerCampagnes() {

        return campagneRepository
                .findAllByOrderByDateDebutDescIdDesc();
    }

    // Recherche une campagne précise par son identifiant.
    @Transactional(readOnly = true)
    public Campagne rechercherCampagne(Long id) {

        return rechercherParId(id);
    }

    /**
     * Recherche une campagne ouverte dont la période
     * comprend la date actuelle.
     */
    @Transactional(readOnly = true)
    public Optional<Campagne> rechercherCampagneActive() {

        LocalDate aujourdHui = dateActuelle();

        return campagneRepository
                .findFirstByStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        StatutCampagne.OUVERTE,
                        aujourdHui,
                        aujourdHui
                );
    }

    // =================== OUVERTURE ====================

    /**
     * Ouvre une campagne valide et ferme les autres
     * campagnes ouvertes dans la même transaction.
     */
    @Transactional
    public Campagne ouvrirCampagne(Long id) {

        validerIdentifiant(id);

        // Verrouille les campagnes avant toute lecture métier.
        List<Campagne> campagnes =
                campagneRepository.verrouillerToutesLesCampagnes();

        Campagne campagne = campagnes.stream()
                .filter(c -> id.equals(c.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new CampagneInexistanteException(
                                "Campagne inexistante avec l'identifiant " + id
                        )
                );

        // Une campagne fermée est dans un état définitif.
        if (campagne.getStatut() == StatutCampagne.FERMEE) {

            throw new IllegalStateException(
                    "Une campagne fermée ne peut pas être rouverte."
            );
        }

        // Vérifie la période avant de fermer les autres campagnes.
        if (!estDansPeriode(
                campagne.getDateDebut(),
                campagne.getDateFin())) {

            throw new IllegalStateException(
                    "Impossible d'ouvrir une campagne future ou expirée."
            );
        }

        // Ferme les autres campagnes ouvertes.
        for (Campagne autre : campagnes) {

            if (!id.equals(autre.getId())
                    && autre.getStatut() == StatutCampagne.OUVERTE) {

                autre.setStatut(StatutCampagne.FERMEE);

                campagneRepository.save(autre);
            }
        }

        // Évite une modification inutile du statut.
        if (campagne.getStatut() == StatutCampagne.OUVERTE) {

            return campagne;
        }

        campagne.setStatut(StatutCampagne.OUVERTE);

        return campagneRepository.save(campagne);
    }

    // =================== FERMETURE ====================

    /**
     * Ferme définitivement une campagne ouverte.
     * Une campagne déjà fermée reste inchangée.
     */
    @Transactional
    public Campagne fermerCampagne(Long id) {

        Campagne campagne = rechercherParId(id);

        if (campagne.getStatut() == StatutCampagne.FERMEE) {

            return campagne;
        }

        if (campagne.getStatut() == StatutCampagne.BROUILLON) {

            throw new IllegalStateException(
                    "Une campagne en brouillon doit être ouverte avant sa fermeture."
            );
        }

        campagne.setStatut(StatutCampagne.FERMEE);

        return campagneRepository.save(campagne);
    }

    // ================== VERIFICATION ==================

    /**
     * Vérifie le statut et la période de validité.
     * Cette méthode pourra être utilisée par B3.
     */
    @Transactional(readOnly = true)
    public boolean estOuverte(Long id) {

        Campagne campagne = rechercherParId(id);

        return campagne.getStatut() == StatutCampagne.OUVERTE
                && estDansPeriode(
                        campagne.getDateDebut(),
                        campagne.getDateFin()
                );
    }

    // ================= METHODES INTERNES ==============

    // Recherche une campagne ou déclenche une exception métier.
    private Campagne rechercherParId(Long id) {

        validerIdentifiant(id);

        return campagneRepository.findById(id)
                .orElseThrow(() ->
                        new CampagneInexistanteException(
                                "Campagne inexistante avec l'identifiant " + id
                        )
                );
    }

    // Refuse les identifiants absents ou négatifs.
    private void validerIdentifiant(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "L'identifiant doit être strictement positif."
            );
        }
    }

    // Copie uniquement les données métier modifiables.
    private void mettreAJourCampagne(
            Campagne campagne,
            CampagneDTO dto) {

        campagne.setLibelle(dto.getLibelle().strip());

        campagne.setAnneeAcademique(
                dto.getAnneeAcademique().strip()
        );

        campagne.setDateDebut(dto.getDateDebut());

        campagne.setDateFin(dto.getDateFin());
    }

    // Centralise les validations nécessaires à l'enregistrement.
    private void validerDonnees(CampagneDTO dto) {

        if (dto == null) {

            throw new IllegalArgumentException(
                    "Les données de la campagne sont obligatoires."
            );
        }

        if (dto.getLibelle() == null
                || dto.getLibelle().isBlank()
                || dto.getLibelle().length() > 150) {

            throw new IllegalArgumentException(
                    "Le libellé doit contenir entre 1 et 150 caractères."
            );
        }

        validerAnneeAcademique(dto.getAnneeAcademique());

        validerPeriode(
                dto.getDateDebut(),
                dto.getDateFin()
        );
    }

    // Vérifie le format et la succession des années universitaires.
    private void validerAnneeAcademique(String annee) {

        if (annee == null
                || !annee.matches("[0-9]{4}-[0-9]{4}")) {

            throw new IllegalArgumentException(
                    "L'année académique doit respecter le format AAAA-AAAA."
            );
        }

        String[] annees = annee.split("-");

        int premiereAnnee = Integer.parseInt(annees[0]);
        int secondeAnnee = Integer.parseInt(annees[1]);

        if (premiereAnnee < 1
                || secondeAnnee != premiereAnnee + 1) {

            throw new IllegalArgumentException(
                    "Les années académiques doivent être consécutives."
            );
        }
    }

    // Vérifie que la date de début précède la date de fin.
    private void validerPeriode(
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateDebut == null || dateFin == null) {

            throw new IllegalArgumentException(
                    "Les dates de début et de fin sont obligatoires."
            );
        }

        if (!dateDebut.isBefore(dateFin)) {

            throw new IllegalArgumentException(
                    "La date de début doit précéder la date de fin."
            );
        }
    }

    // Retourne la date actuelle selon le fuseau du Cameroun.
    private LocalDate dateActuelle() {

        return LocalDate.now(ZONE_UNIVERSITE);
    }

    // Vérifie une période en incluant ses deux dates limites.
    private boolean estDansPeriode(
            LocalDate dateDebut,
            LocalDate dateFin) {

        LocalDate aujourdHui = dateActuelle();

        return dateDebut != null
                && dateFin != null
                && !aujourdHui.isBefore(dateDebut)
                && !aujourdHui.isAfter(dateFin);
    }
}
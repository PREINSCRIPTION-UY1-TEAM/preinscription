package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutCampagne;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Représente une campagne de préinscription universitaire.
 * Assure la persistance, la traçabilité et le contrôle
 * des modifications concurrentes d'une même campagne.
 */
@Entity
@Table(
        name = "campagnes",
        indexes = {
                @Index(
                        name = "idx_campagnes_statut_periode",
                        columnList = "statut,date_debut,date_fin"
                )
        }
)
public class Campagne {

    // Identifiant unique généré automatiquement.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom officiel de la campagne.
    @Column(nullable = false, length = 150)
    private String libelle;

    // Année universitaire au format AAAA-AAAA.
    @Column(
            name = "annee_academique",
            nullable = false,
            length = 9
    )
    private String anneeAcademique;

    // Premier jour de validité de la campagne.
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    // Dernier jour de validité de la campagne.
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    // Une nouvelle campagne commence en état BROUILLON.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCampagne statut = StatutCampagne.BROUILLON;

    // Date de création non modifiable après insertion.
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    // Date de la dernière modification.
    @Column(nullable = false)
    private LocalDateTime dateModification;

    // Empêche l'écrasement d'une modification plus récente.
    @Version
    private Long version;

    // Constructeur obligatoire pour JPA.
    public Campagne() {
    }

    /**
     * Initialise les données avant le premier
     * enregistrement dans la base.
     */
    @PrePersist
    protected void avantCreation() {

        dateCreation = LocalDateTime.now();
        dateModification = dateCreation;

        if (statut == null) {
            statut = StatutCampagne.BROUILLON;
        }
    }

    /**
     * Actualise la date de modification avant
     * chaque mise à jour de la campagne.
     */
    @PreUpdate
    protected void avantModification() {
        dateModification = LocalDateTime.now();
    }

    // ================= GETTERS ET SETTERS =================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getAnneeAcademique() {
        return anneeAcademique;
    }

    public void setAnneeAcademique(String anneeAcademique) {
        this.anneeAcademique = anneeAcademique;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutCampagne getStatut() {
        return statut;
    }

    public void setStatut(StatutCampagne statut) {
        this.statut = statut;
    }

    // Ces attributs sont gérés automatiquement par JPA.

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public Long getVersion() {
        return version;
    }
}
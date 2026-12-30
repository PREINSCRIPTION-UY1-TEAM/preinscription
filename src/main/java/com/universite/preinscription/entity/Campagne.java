package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutCampagne;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Représente une campagne de préinscription.
 * Assure la persistance, la traçabilité et
 * la protection contre les modifications concurrentes.
 */
@Entity
@Table(
        name = "campagnes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_campagnes_cle_ouverture",
                        columnNames = "cle_ouverture"
                )
        },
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

    // Premier jour de validité.
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    // Dernier jour de validité.
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    // Toute nouvelle campagne commence en BROUILLON.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCampagne statut = StatutCampagne.BROUILLON;

    /**
     * Vaut 1 lorsque la campagne est ouverte.
     * Vaut NULL dans les autres états.
     * La contrainte unique interdit deux clés égales à 1.
     */
    @Column(name = "cle_ouverture")
    private Integer cleOuverture;

    // Date de création non modifiable.
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    // Date de la dernière modification.
    @Column(nullable = false)
    private LocalDateTime dateModification;

    // Contrôle optimiste des modifications concurrentes.
    @Version
    private Long version;

    // Constructeur obligatoire pour JPA.
    public Campagne() {
    }

    // Initialise les données avant le premier enregistrement.
    @PrePersist
    protected void avantCreation() {

        dateCreation = LocalDateTime.now();
        dateModification = dateCreation;

        if (statut == null) {
            statut = StatutCampagne.BROUILLON;
        }

        synchroniserCleOuverture();
    }

    // Actualise les données avant chaque modification.
    @PreUpdate
    protected void avantModification() {

        dateModification = LocalDateTime.now();

        synchroniserCleOuverture();
    }

    // Maintient la cohérence entre le statut et la clé unique.
    private void synchroniserCleOuverture() {

        cleOuverture =
                statut == StatutCampagne.OUVERTE ? 1 : null;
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

        synchroniserCleOuverture();
    }

    // Attributs gérés automatiquement par JPA.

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
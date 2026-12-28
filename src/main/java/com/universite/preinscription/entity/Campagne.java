package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutCampagne;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Entité JPA représentant une campagne de préinscription.
 * Une instance correspond à une ligne de la table « campagnes ».
 * Les champs sont manipulés par le service avant leur persistance.
 */
@Entity
@Table(name = "campagnes")
public class Campagne {

    // Identifiant technique généré automatiquement par la base de données.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom officiel présenté aux utilisateurs dans les interfaces.
    @Column(nullable = false, length = 150)
    private String libelle;

    // Période universitaire, par exemple « 2026-2027 ».
    @Column(name = "annee_academique", nullable = false, length = 20)
    private String anneeAcademique;

    // Première date à partir de laquelle la campagne peut être ouverte.
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    // Dernière date pendant laquelle la campagne est valable.
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    // Stockage SQL de l'énumération sous forme de texte : BROUILLON, OUVERTE ou FERMEE.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCampagne statut = StatutCampagne.BROUILLON;

    // Constructeur vide requis par JPA pour instancier les objets persistés.
    public Campagne() {
    }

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
}

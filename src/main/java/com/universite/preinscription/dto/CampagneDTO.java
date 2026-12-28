package com.universite.preinscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO utilisé pour transférer les informations saisies dans le formulaire
 * de création ou de modification d'une campagne.
 * Les annotations Jakarta Validation sont vérifiées côté serveur.
 */
public class CampagneDTO {

    // Le libellé est obligatoire et limité à 150 caractères.
    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 150, message = "Le libellé ne peut pas dépasser 150 caractères")
    private String libelle;

    // L'année académique est obligatoire, par exemple « 2026-2027 ».
    @NotBlank(message = "L'année académique est obligatoire")
    @Size(max = 20, message = "L'année académique ne peut pas dépasser 20 caractères")
    private String anneeAcademique;

    // LocalDate permet au moteur MVC de convertir une date HTML « AAAA-MM-JJ ».
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    // Cette date doit être strictement postérieure à la date de début.
    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    // Constructeur sans argument exigé par Spring MVC et les formulaires Thymeleaf.
    public CampagneDTO() {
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
}

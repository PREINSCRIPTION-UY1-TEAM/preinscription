package com.universite.preinscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class CampagneDTO {

    @NotBlank(message = "Le libellé est obligatoire.")
    @Size(
            max = 150,
            message = "Le libellé ne peut pas dépasser 150 caractères."
    )
    private String libelle;

    @NotBlank(message = "L'année académique est obligatoire.")
    @Pattern(
            regexp = "[0-9]{4}-[0-9]{4}",
            message = "L'année académique doit respecter le format AAAA-AAAA."
    )
    private String anneeAcademique;

    @NotNull(message = "La date de début est obligatoire.")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire.")
    private LocalDate dateFin;

    public CampagneDTO() {
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle == null
                ? null
                : libelle.strip();
    }

    public String getAnneeAcademique() {
        return anneeAcademique;
    }

    public void setAnneeAcademique(String anneeAcademique) {
        this.anneeAcademique = anneeAcademique == null
                ? null
                : anneeAcademique.strip();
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
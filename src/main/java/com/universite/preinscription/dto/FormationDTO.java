package com.universite.preinscription.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class FormationDTO {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 20, message = "Le code ne doit pas dépasser 20 caractères")
    @Pattern(
        regexp = "[a-zA-Z0-9_-]+",
        message = "Le code contient des caractères invalides"
    )
    private String code;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @NotBlank(message = "Le niveau est obligatoire")
    @Size(max = 50, message = "Le niveau ne doit pas dépasser 50 caractères")
    private String niveau;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean actif = true;

    // Constructeur utilisé notamment par les tests Java.
    public FormationDTO() {
    }

    // Constructeur réservé à la réception des données JSON.
    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public FormationDTO(
            @JsonProperty("code") String code,
            @JsonProperty("nom") String nom,
            @JsonProperty("niveau") String niveau) {

        this.code = code;
        this.nom = nom;
        this.niveau = niveau;
    }

    // Constructeur utilisé par FormationService.
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public FormationDTO(
            Long id,
            String code,
            String nom,
            String niveau,
            boolean actif) {

        this.id = id;
        this.code = code;
        this.nom = nom;
        this.niveau = niveau;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
package com.universite.preinscription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class FormationDTO {
    private Long id;

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 20, message = "Le code ne doit pas dépasser 20 caracteres")
    private String code; 

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caracteres")
    private String nom;

    @NotBlank(message = "Le niveau est obligatoire")
    @Size(max = 50, message = "Le niveau ne doit pas dépasser 50 caracteres")
    private String niveau;

    @NotNull(message = "Le statut de la formation est obligatoire")
    private boolean actif;

    public FormationDTO() {

    }
    public FormationDTO(Long id, String code, String nom, String niveau, boolean actif) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.niveau = niveau;
        this.actif = actif;
    }

    public Long getId(){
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
    public Boolean isActif() {
        return actif;
    }
    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}
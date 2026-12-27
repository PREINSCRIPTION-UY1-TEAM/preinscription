package com.universite.preinscription.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Données d'identification reçues par l'API lors d'une connexion. */
public class ConnexionDTO {

    @NotBlank(message = "L'adresse email est obligatoire.")
    @Email(message = "L'adresse email est invalide.")
    @Size(max = 254)
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    private String motDePasse;

    public ConnexionDTO() { }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}

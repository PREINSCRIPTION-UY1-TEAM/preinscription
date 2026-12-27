
package com.universite.preinscription.entity;

import com.universite.preinscription.enums.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "utilisateurs",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_utilisateurs_email",
            columnNames = "email"
        )
    }
)
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    /**
     * Adresse email unique permettant d'identifier
     * un utilisateur lors de son authentification.
     *
     * L'unicité est garantie par la contrainte
     * uk_utilisateurs_email définie sur la table.
     *
     * Cette contrainte protège également la base
     * contre les inscriptions concurrentes.
     */
    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 255)
    private String motDePasse;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.CANDIDAT;

    @Column(nullable = false)
    private boolean actif = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    // Constructeur sans argument
    public Utilisateur() {
    }

    // Initialisation avant insertion dans la BDD
    @PrePersist
    protected void avantCreation() {
        dateCreation = LocalDateTime.now();
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}

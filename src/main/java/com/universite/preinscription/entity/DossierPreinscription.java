package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutDossier;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dossiers_preinscription")
public class DossierPreinscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Utilisateur candidat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDossier statut = StatutDossier.BROUILLON;

    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private LocalDateTime dateSoumission;

    @Column(unique = true)
    private String codeSuivi;

    private String motifRejet;

    @PrePersist
    void avantCreation() {
        dateCreation = LocalDateTime.now();
        dateModification = dateCreation;
    }

    @PreUpdate
    void avantModification() {
        dateModification = LocalDateTime.now();
    }

    public DossierPreinscription() {
    }

    public DossierPreinscription(Long id) {
        this.id = id;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getCandidat() { return candidat; }
    public void setCandidat(Utilisateur candidat) { this.candidat = candidat; }
    public StatutDossier getStatut() { return statut; }
    public void setStatut(StatutDossier statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public LocalDateTime getDateModification() { return dateModification; }
    public LocalDateTime getDateSoumission() { return dateSoumission; }
    public void setDateSoumission(LocalDateTime date) { this.dateSoumission = date; }
    public String getCodeSuivi() { return codeSuivi; }
    public void setCodeSuivi(String codeSuivi) { this.codeSuivi = codeSuivi; }
    public String getMotifRejet() { return motifRejet; }
    public void setMotifRejet(String motifRejet) { this.motifRejet = motifRejet; }
}

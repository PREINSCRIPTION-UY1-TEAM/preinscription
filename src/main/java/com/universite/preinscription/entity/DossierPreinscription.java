package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutDossier;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "dossiers_preinscription",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_dossiers_code_suivi",
            columnNames = "code_suivi"
        )
    },
    indexes = {
        @Index(
            name = "idx_dossiers_candidat",
            columnList = "candidat_id"
        ),
        @Index(
            name = "idx_dossiers_statut",
            columnList = "statut"
        )
    }
)
public class DossierPreinscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Utilisateur candidat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutDossier statut = StatutDossier.BROUILLON;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false)
    private LocalDateTime dateModification;

    private LocalDateTime dateSoumission;

    @Column(name = "code_suivi", length = 50)
    private String codeSuivi;

    @Column(length = 1000)
    private String motifRejet;

    @Version
    private Long version;

    public DossierPreinscription() {
    }

    // Constructeur conservé pour la compatibilité avec C1.
    public DossierPreinscription(Long id) {
        this.id = id;
    }

    @PrePersist
    protected void avantCreation() {

        dateCreation = LocalDateTime.now();
        dateModification = dateCreation;

        if (statut == null) {
            statut = StatutDossier.BROUILLON;
        }
    }

    @PreUpdate
    protected void avantModification() {
        dateModification = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getCandidat() {
        return candidat;
    }

    public void setCandidat(Utilisateur candidat) {
        this.candidat = candidat;
    }

    public StatutDossier getStatut() {
        return statut;
    }

    public void setStatut(StatutDossier statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public LocalDateTime getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDateTime dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public String getCodeSuivi() {
        return codeSuivi;
    }

    public void setCodeSuivi(String codeSuivi) {
        this.codeSuivi = codeSuivi;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public Long getVersion() {
        return version;
    }
}
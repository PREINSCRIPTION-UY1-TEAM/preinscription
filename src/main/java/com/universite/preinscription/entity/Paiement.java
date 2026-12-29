package com.universite.preinscription.entity;

import com.universite.preinscription.enums.StatutPaiement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;



@Entity
@Table(
    name = "paiement",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_paiement_reference", columnNames = "reference"),
        @UniqueConstraint(name = "uk_paiement_dossier", columnNames = "dossier_id")
    }
) 

   /*  @Entity
    @Table(
    name = "paiement",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_paiement_dossier", columnNames = {"dossier_id"}),
        @UniqueConstraint(name = "uk_paiement_reference_canal", columnNames = {"reference", "canal"})
    }
    )
    */


public class Paiement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierPreinscription dossier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 100)
    private String reference;

    @Column(name = "date_paiement", nullable = false)
    private LocalDate datePaiement;

    @Column(name = "chemin_justificatif", nullable = false, length = 500)
    private String cheminJustificatif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    @Column(name = "date_enregistrement", nullable = false, updatable = false)
    private LocalDateTime dateEnregistrement;

    @PrePersist
    protected void onCreate() {
        if (this.dateEnregistrement == null) {
            this.dateEnregistrement = LocalDateTime.now();
        }
        if (this.statut == null) {
            this.statut = StatutPaiement.EN_ATTENTE;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public DossierPreinscription getDossier() { return dossier; }
    public void setDossier(DossierPreinscription dossier) { this.dossier = dossier; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }

    public String getCheminJustificatif() { return cheminJustificatif; }
    public void setCheminJustificatif(String cheminJustificatif) { this.cheminJustificatif = cheminJustificatif; }

    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }

    public LocalDateTime getDateEnregistrement() { return dateEnregistrement; }
    public void setDateEnregistrement(LocalDateTime dateEnregistrement) { this.dateEnregistrement = dateEnregistrement; }
}

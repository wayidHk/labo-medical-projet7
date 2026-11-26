package com.inptic.labomedical.entity;

import com.inptic.labomedical.entity.enums.StatutDemande;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demandes_analyse")
public class DemandeAnalyse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false, unique = true, length = 25)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Column(name = "medecin_prescripteur", length = 120)
    private String medecinPrescripteur;

    @Column(name = "observations", length = 500)
    private String observations;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutDemande statut = StatutDemande.RECU;

    @Column(name = "cree_par", nullable = false, length = 60)
    private String creePar;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "date_remise")
    private LocalDateTime dateRemise;

    @OneToMany(mappedBy = "demandeAnalyse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Resultat> resultats = new ArrayList<>();

    @OneToOne(mappedBy = "demandeAnalyse", cascade = CascadeType.ALL, orphanRemoval = true)
    private Facture facture;

    public DemandeAnalyse() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.dateDemande == null) {
            this.dateDemande = LocalDateTime.now();
        }
        if (this.statut == null) {
            this.statut = StatutDemande.RECU;
        }
    }

    public boolean isTousResultatsValides() {
        return resultats != null && !resultats.isEmpty() && resultats.stream().allMatch(Resultat::isValide);
    }

    public long getNombreResultatsValides() {
        if (resultats == null) {
            return 0;
        }
        return resultats.stream().filter(Resultat::isValide).count();
    }

    public long getNombreResultatsAnormaux() {
        if (resultats == null) {
            return 0;
        }
        return resultats.stream().filter(Resultat::isAnormal).count();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDateTime dateDemande) {
        this.dateDemande = dateDemande;
    }

    public String getMedecinPrescripteur() {
        return medecinPrescripteur;
    }

    public void setMedecinPrescripteur(String medecinPrescripteur) {
        this.medecinPrescripteur = medecinPrescripteur;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public String getCreePar() {
        return creePar;
    }

    public void setCreePar(String creePar) {
        this.creePar = creePar;
    }

    public LocalDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public LocalDateTime getDateRemise() {
        return dateRemise;
    }

    public void setDateRemise(LocalDateTime dateRemise) {
        this.dateRemise = dateRemise;
    }

    public List<Resultat> getResultats() {
        return resultats;
    }

    public void setResultats(List<Resultat> resultats) {
        this.resultats = resultats;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFacture(Facture facture) {
        this.facture = facture;
    }
}

package com.inptic.labomedical.entity;

import com.inptic.labomedical.entity.enums.NiveauAlerte;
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
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "resultats")
public class Resultat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_analyse_id", nullable = false)
    private DemandeAnalyse demandeAnalyse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analyse_id", nullable = false)
    private Analyse analyse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valeur_reference_id")
    private ValeurReference valeurReference;

    @Column(name = "valeur_numerique", precision = 10, scale = 3)
    private BigDecimal valeurNumerique;

    @Column(name = "valeur_texte", length = 255)
    private String valeurTexte;

    @Column(name = "unite", length = 30)
    private String unite;

    @Column(name = "borne_min_snapshot", precision = 10, scale = 3)
    private BigDecimal borneMinSnapshot;

    @Column(name = "borne_max_snapshot", precision = 10, scale = 3)
    private BigDecimal borneMaxSnapshot;

    @Column(name = "anormal", nullable = false)
    private boolean anormal = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveau_alerte", nullable = false, length = 15)
    private NiveauAlerte niveauAlerte = NiveauAlerte.NORMAL;

    @Column(name = "valide", nullable = false)
    private boolean valide = false;

    @Column(name = "commentaire_technique", length = 500)
    private String commentaireTechnique;

    @Column(name = "interpretation_biologiste", length = 500)
    private String interpretationBiologiste;

    @Column(name = "saisi_par", length = 60)
    private String saisiPar;

    @Column(name = "date_saisie")
    private LocalDateTime dateSaisie;

    @Column(name = "valide_par", length = 60)
    private String validePar;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    public Resultat() {
    }

    public boolean isSaisi() {
        return valeurNumerique != null || (valeurTexte != null && !valeurTexte.isBlank());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DemandeAnalyse getDemandeAnalyse() {
        return demandeAnalyse;
    }

    public void setDemandeAnalyse(DemandeAnalyse demandeAnalyse) {
        this.demandeAnalyse = demandeAnalyse;
    }

    public Analyse getAnalyse() {
        return analyse;
    }

    public void setAnalyse(Analyse analyse) {
        this.analyse = analyse;
    }

    public ValeurReference getValeurReference() {
        return valeurReference;
    }

    public void setValeurReference(ValeurReference valeurReference) {
        this.valeurReference = valeurReference;
    }

    public BigDecimal getValeurNumerique() {
        return valeurNumerique;
    }

    public void setValeurNumerique(BigDecimal valeurNumerique) {
        this.valeurNumerique = valeurNumerique;
    }

    public String getValeurTexte() {
        return valeurTexte;
    }

    public void setValeurTexte(String valeurTexte) {
        this.valeurTexte = valeurTexte;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public BigDecimal getBorneMinSnapshot() {
        return borneMinSnapshot;
    }

    public void setBorneMinSnapshot(BigDecimal borneMinSnapshot) {
        this.borneMinSnapshot = borneMinSnapshot;
    }

    public BigDecimal getBorneMaxSnapshot() {
        return borneMaxSnapshot;
    }

    public void setBorneMaxSnapshot(BigDecimal borneMaxSnapshot) {
        this.borneMaxSnapshot = borneMaxSnapshot;
    }

    public boolean isAnormal() {
        return anormal;
    }

    public void setAnormal(boolean anormal) {
        this.anormal = anormal;
    }

    public NiveauAlerte getNiveauAlerte() {
        return niveauAlerte;
    }

    public void setNiveauAlerte(NiveauAlerte niveauAlerte) {
        this.niveauAlerte = niveauAlerte;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    public String getCommentaireTechnique() {
        return commentaireTechnique;
    }

    public void setCommentaireTechnique(String commentaireTechnique) {
        this.commentaireTechnique = commentaireTechnique;
    }

    public String getInterpretationBiologiste() {
        return interpretationBiologiste;
    }

    public void setInterpretationBiologiste(String interpretationBiologiste) {
        this.interpretationBiologiste = interpretationBiologiste;
    }

    public String getSaisiPar() {
        return saisiPar;
    }

    public void setSaisiPar(String saisiPar) {
        this.saisiPar = saisiPar;
    }

    public LocalDateTime getDateSaisie() {
        return dateSaisie;
    }

    public void setDateSaisie(LocalDateTime dateSaisie) {
        this.dateSaisie = dateSaisie;
    }

    public String getValidePar() {
        return validePar;
    }

    public void setValidePar(String validePar) {
        this.validePar = validePar;
    }

    public LocalDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }
}

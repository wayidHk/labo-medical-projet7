package com.inptic.labomedical.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "valeurs_reference")
public class ValeurReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analyse_id", nullable = false)
    private Analyse analyse;

    @Column(name = "parametre", nullable = false, length = 120)
    private String parametre;

    @Column(name = "unite", nullable = false, length = 30)
    private String unite;

    /**
     * Valeur attendue : "TOUS", "M" ou "F".
     */
    @Column(name = "sexe_applicable", nullable = false, length = 10)
    private String sexeApplicable = "TOUS";

    @Column(name = "age_min", nullable = false)
    private Integer ageMin = 0;

    @Column(name = "age_max", nullable = false)
    private Integer ageMax = 120;

    @Column(name = "borne_min", nullable = false, precision = 10, scale = 3)
    private BigDecimal borneMin;

    @Column(name = "borne_max", nullable = false, precision = 10, scale = 3)
    private BigDecimal borneMax;

    @Column(name = "commentaire", length = 255)
    private String commentaire;

    public ValeurReference() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Analyse getAnalyse() {
        return analyse;
    }

    public void setAnalyse(Analyse analyse) {
        this.analyse = analyse;
    }

    public String getParametre() {
        return parametre;
    }

    public void setParametre(String parametre) {
        this.parametre = parametre;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public String getSexeApplicable() {
        return sexeApplicable;
    }

    public void setSexeApplicable(String sexeApplicable) {
        this.sexeApplicable = sexeApplicable;
    }

    public Integer getAgeMin() {
        return ageMin;
    }

    public void setAgeMin(Integer ageMin) {
        this.ageMin = ageMin;
    }

    public Integer getAgeMax() {
        return ageMax;
    }

    public void setAgeMax(Integer ageMax) {
        this.ageMax = ageMax;
    }

    public BigDecimal getBorneMin() {
        return borneMin;
    }

    public void setBorneMin(BigDecimal borneMin) {
        this.borneMin = borneMin;
    }

    public BigDecimal getBorneMax() {
        return borneMax;
    }

    public void setBorneMax(BigDecimal borneMax) {
        this.borneMax = borneMax;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}

package com.inptic.labomedical.dto;

import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ResultatSaisieDto {

    private Long resultatId;
    private String analyseCode;
    private String analyseLibelle;
    private String unite;
    private BigDecimal borneMin;
    private BigDecimal borneMax;
    private boolean valide;
    private boolean anormal;

    private BigDecimal valeurNumerique;

    @Size(max = 255, message = "La valeur textuelle ne doit pas dépasser 255 caractères.")
    private String valeurTexte;

    @Size(max = 500, message = "Le commentaire technique ne doit pas dépasser 500 caractères.")
    private String commentaireTechnique;

    public Long getResultatId() {
        return resultatId;
    }

    public void setResultatId(Long resultatId) {
        this.resultatId = resultatId;
    }

    public String getAnalyseCode() {
        return analyseCode;
    }

    public void setAnalyseCode(String analyseCode) {
        this.analyseCode = analyseCode;
    }

    public String getAnalyseLibelle() {
        return analyseLibelle;
    }

    public void setAnalyseLibelle(String analyseLibelle) {
        this.analyseLibelle = analyseLibelle;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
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

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    public boolean isAnormal() {
        return anormal;
    }

    public void setAnormal(boolean anormal) {
        this.anormal = anormal;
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

    public String getCommentaireTechnique() {
        return commentaireTechnique;
    }

    public void setCommentaireTechnique(String commentaireTechnique) {
        this.commentaireTechnique = commentaireTechnique;
    }
}

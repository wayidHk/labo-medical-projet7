package com.inptic.labomedical.dto;

import com.inptic.labomedical.entity.DemandeAnalyse;
import java.math.BigDecimal;
import java.util.List;

public class DashboardStatsDto {

    private long totalPatients;
    private long totalAnalysesCatalogue;
    private long totalDemandes;
    private long demandesRecues;
    private long demandesEnCours;
    private long demandesValidees;
    private long demandesRemises;
    private long resultatsEnAttenteValidation;
    private long resultatsAnormaux;
    private BigDecimal chiffreAffairesFacture;
    private BigDecimal chiffreAffairesEncaisse;
    private long facturesImpayees;
    private List<DemandeAnalyse> dernieresDemandes;

    public long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public long getTotalAnalysesCatalogue() {
        return totalAnalysesCatalogue;
    }

    public void setTotalAnalysesCatalogue(long totalAnalysesCatalogue) {
        this.totalAnalysesCatalogue = totalAnalysesCatalogue;
    }

    public long getTotalDemandes() {
        return totalDemandes;
    }

    public void setTotalDemandes(long totalDemandes) {
        this.totalDemandes = totalDemandes;
    }

    public long getDemandesRecues() {
        return demandesRecues;
    }

    public void setDemandesRecues(long demandesRecues) {
        this.demandesRecues = demandesRecues;
    }

    public long getDemandesEnCours() {
        return demandesEnCours;
    }

    public void setDemandesEnCours(long demandesEnCours) {
        this.demandesEnCours = demandesEnCours;
    }

    public long getDemandesValidees() {
        return demandesValidees;
    }

    public void setDemandesValidees(long demandesValidees) {
        this.demandesValidees = demandesValidees;
    }

    public long getDemandesRemises() {
        return demandesRemises;
    }

    public void setDemandesRemises(long demandesRemises) {
        this.demandesRemises = demandesRemises;
    }

    public long getResultatsEnAttenteValidation() {
        return resultatsEnAttenteValidation;
    }

    public void setResultatsEnAttenteValidation(long resultatsEnAttenteValidation) {
        this.resultatsEnAttenteValidation = resultatsEnAttenteValidation;
    }

    public long getResultatsAnormaux() {
        return resultatsAnormaux;
    }

    public void setResultatsAnormaux(long resultatsAnormaux) {
        this.resultatsAnormaux = resultatsAnormaux;
    }

    public BigDecimal getChiffreAffairesFacture() {
        return chiffreAffairesFacture;
    }

    public void setChiffreAffairesFacture(BigDecimal chiffreAffairesFacture) {
        this.chiffreAffairesFacture = chiffreAffairesFacture;
    }

    public BigDecimal getChiffreAffairesEncaisse() {
        return chiffreAffairesEncaisse;
    }

    public void setChiffreAffairesEncaisse(BigDecimal chiffreAffairesEncaisse) {
        this.chiffreAffairesEncaisse = chiffreAffairesEncaisse;
    }

    public long getFacturesImpayees() {
        return facturesImpayees;
    }

    public void setFacturesImpayees(long facturesImpayees) {
        this.facturesImpayees = facturesImpayees;
    }

    public List<DemandeAnalyse> getDernieresDemandes() {
        return dernieresDemandes;
    }

    public void setDernieresDemandes(List<DemandeAnalyse> dernieresDemandes) {
        this.dernieresDemandes = dernieresDemandes;
    }
}

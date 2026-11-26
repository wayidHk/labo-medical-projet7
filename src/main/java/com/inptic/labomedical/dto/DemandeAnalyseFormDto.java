package com.inptic.labomedical.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class DemandeAnalyseFormDto {

    @NotNull(message = "Veuillez sélectionner un patient.")
    private Long patientId;

    @Size(max = 120, message = "Le nom du médecin prescripteur ne doit pas dépasser 120 caractères.")
    private String medecinPrescripteur;

    @Size(max = 500, message = "Les observations ne doivent pas dépasser 500 caractères.")
    private String observations;

    @NotEmpty(message = "Veuillez sélectionner au moins une analyse.")
    private List<Long> analyseIds = new ArrayList<>();

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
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

    public List<Long> getAnalyseIds() {
        return analyseIds;
    }

    public void setAnalyseIds(List<Long> analyseIds) {
        this.analyseIds = analyseIds;
    }
}

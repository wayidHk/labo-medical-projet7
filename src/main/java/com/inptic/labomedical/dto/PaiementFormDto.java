package com.inptic.labomedical.dto;

import com.inptic.labomedical.entity.enums.ModePaiement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class PaiementFormDto {

    @NotNull(message = "Le montant payé est obligatoire.")
    @DecimalMin(value = "1.0", message = "Le montant du paiement doit être supérieur à 0 FCFA.")
    private BigDecimal montant;

    @NotNull(message = "Veuillez choisir un mode de paiement.")
    private ModePaiement modePaiement;

    @Size(max = 255, message = "Les observations ne doivent pas dépasser 255 caractères.")
    private String observations;

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(ModePaiement modePaiement) {
        this.modePaiement = modePaiement;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }
}

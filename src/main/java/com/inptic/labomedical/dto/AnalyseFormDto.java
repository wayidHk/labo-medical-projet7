package com.inptic.labomedical.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class AnalyseFormDto {

    private Long id;

    @NotBlank(message = "Le code de l'analyse est obligatoire.")
    @Size(max = 20, message = "Le code ne doit pas dépasser 20 caractères.")
    private String code;

    @NotBlank(message = "Le libellé de l'analyse est obligatoire.")
    @Size(max = 150, message = "Le libellé ne doit pas dépasser 150 caractères.")
    private String libelle;

    @NotBlank(message = "La catégorie est obligatoire.")
    @Size(max = 80, message = "La catégorie ne doit pas dépasser 80 caractères.")
    private String categorie;

    @NotNull(message = "Le tarif en FCFA est obligatoire.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le tarif doit être strictement positif.")
    private BigDecimal tarif;

    @NotNull(message = "Le délai estimé en heures est obligatoire.")
    @Min(value = 1, message = "Le délai doit être d'au moins 1 heure.")
    private Integer delaiHeures = 24;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
    private String description;

    private boolean actif = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public BigDecimal getTarif() {
        return tarif;
    }

    public void setTarif(BigDecimal tarif) {
        this.tarif = tarif;
    }

    public Integer getDelaiHeures() {
        return delaiHeures;
    }

    public void setDelaiHeures(Integer delaiHeures) {
        this.delaiHeures = delaiHeures;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

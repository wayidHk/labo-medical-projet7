package com.inptic.labomedical.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ValeurReferenceFormDto {

    private Long id;

    @NotBlank(message = "Le nom du paramètre est obligatoire.")
    @Size(max = 120, message = "Le paramètre ne doit pas dépasser 120 caractères.")
    private String parametre;

    @NotBlank(message = "L'unité de mesure est obligatoire.")
    @Size(max = 30, message = "L'unité ne doit pas dépasser 30 caractères.")
    private String unite;

    @NotBlank(message = "Le sexe applicable est obligatoire.")
    private String sexeApplicable = "TOUS";

    @NotNull(message = "L'âge minimum est obligatoire.")
    @Min(value = 0, message = "L'âge minimum doit être positif ou nul.")
    private Integer ageMin = 0;

    @NotNull(message = "L'âge maximum est obligatoire.")
    @Max(value = 130, message = "L'âge maximum ne peut pas dépasser 130 ans.")
    private Integer ageMax = 120;

    @NotNull(message = "La borne minimale est obligatoire.")
    private BigDecimal borneMin;

    @NotNull(message = "La borne maximale est obligatoire.")
    private BigDecimal borneMax;

    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères.")
    private String commentaire;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

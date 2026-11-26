package com.inptic.labomedical.dto;

import com.inptic.labomedical.entity.enums.Sexe;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class PatientFormDto {

    private Long id;

    @NotBlank(message = "Le nom du patient est obligatoire.")
    @Size(max = 80, message = "Le nom ne doit pas dépasser 80 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom du patient est obligatoire.")
    @Size(max = 80, message = "Le prénom ne doit pas dépasser 80 caractères.")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire.")
    @Past(message = "La date de naissance doit être antérieure à aujourd'hui.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;

    @NotNull(message = "Le sexe du patient est obligatoire.")
    private Sexe sexe;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères.")
    private String telephone;

    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 120, message = "L'adresse e-mail ne doit pas dépasser 120 caractères.")
    private String email;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères.")
    private String adresse;

    private Long utilisateurId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public void setSexe(Sexe sexe) {
        this.sexe = sexe;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }
}

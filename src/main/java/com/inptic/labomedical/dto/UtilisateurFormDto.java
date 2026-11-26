package com.inptic.labomedical.dto;

import com.inptic.labomedical.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UtilisateurFormDto {

    private Long id;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
    @Size(min = 3, max = 60, message = "Le nom d'utilisateur doit contenir entre 3 et 60 caractères.")
    private String username;

    @Size(max = 100, message = "Le mot de passe ne doit pas dépasser 100 caractères.")
    private String motDePasse;

    @NotBlank(message = "Le nom complet est obligatoire.")
    @Size(max = 120, message = "Le nom complet ne doit pas dépasser 120 caractères.")
    private String nomComplet;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 120, message = "L'adresse e-mail ne doit pas dépasser 120 caractères.")
    private String email;

    @NotNull(message = "Le rôle est obligatoire.")
    private Role role;

    private boolean actif = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

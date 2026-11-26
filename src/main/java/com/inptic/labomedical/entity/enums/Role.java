package com.inptic.labomedical.entity.enums;

public enum Role {
    ADMIN("Administrateur"),
    ACCUEIL("Agent d'accueil"),
    TECHNICIEN("Technicien de laboratoire"),
    BIOLOGISTE("Biologiste"),
    PATIENT("Patient");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

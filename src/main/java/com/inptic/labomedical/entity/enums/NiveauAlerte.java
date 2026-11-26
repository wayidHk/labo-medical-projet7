package com.inptic.labomedical.entity.enums;

public enum NiveauAlerte {
    NORMAL("Normal"),
    BAS("Bas"),
    ELEVE("Élevé");

    private final String libelle;

    NiveauAlerte(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

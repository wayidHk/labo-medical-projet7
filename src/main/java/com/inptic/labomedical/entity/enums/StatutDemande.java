package com.inptic.labomedical.entity.enums;

public enum StatutDemande {
    RECU("Reçu"),
    EN_COURS("En cours"),
    VALIDE("Validé"),
    REMIS("Remis");

    private final String libelle;

    StatutDemande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

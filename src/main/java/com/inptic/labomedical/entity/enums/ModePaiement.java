package com.inptic.labomedical.entity.enums;

public enum ModePaiement {
    ESPECES("Espèces"),
    AIRTEL_MONEY("Airtel Money"),
    MOOV_MONEY("Moov Money"),
    CARTE("Carte bancaire"),
    ASSURANCE_CNAMGS("Assurance CNAMGS");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

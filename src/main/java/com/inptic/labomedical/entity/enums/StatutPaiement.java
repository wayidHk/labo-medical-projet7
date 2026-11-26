package com.inptic.labomedical.entity.enums;

public enum StatutPaiement {
    EN_ATTENTE("En attente"),
    PARTIELLE("Partielle"),
    PAYEE("Payée");

    private final String libelle;

    StatutPaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

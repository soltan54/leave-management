package com.conges.model;

public enum Role {
    EMPLOYE("Employé"),
    MANAGER("Manager"),
    ADMIN("Administrateur");
    
    private final String libelle;
    
    Role(String libelle) {
        this.libelle = libelle;
    }
    
    public String getLibelle() {
        return libelle;
    }
}

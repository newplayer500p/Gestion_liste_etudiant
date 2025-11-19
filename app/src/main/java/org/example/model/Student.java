package org.example.model;

import java.time.LocalDate;

public class Student {
    private String numeroInscription;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String niveau;
    private String numeroTel;
    private String sexe; // "garcon" ou "fille"

    public Student() {
    }

    public Student(String numeroInscription, String nom, String prenom, LocalDate dateNaissance, String niveau,
            String numeroTel, String sexe) {
        this.numeroInscription = numeroInscription;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.niveau = niveau;
        this.numeroTel = numeroTel;
        this.sexe = sexe;
    }

    // Getters et setters
    public String getNumeroInscription() {
        return numeroInscription;
    }

    public void setNumeroInscription(String numeroInscription) {
        this.numeroInscription = numeroInscription;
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

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getNumeroTel() {
        return numeroTel;
    }

    public void setNumeroTel(String numeroTel) {
        this.numeroTel = numeroTel;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }
}
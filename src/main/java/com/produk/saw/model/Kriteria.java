package com.produk.saw.model;

import java.time.LocalDateTime;

/**
 * Model class for Kriteria entity
 */
public class Kriteria {
    private String idKriteria;
    private String namaKriteria;
    private String atribut;
    private double bobot;
    private int createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Kriteria() {
    }

    public Kriteria(String idKriteria, String namaKriteria, String atribut, double bobot) {
        this.idKriteria = idKriteria;
        this.namaKriteria = namaKriteria;
        this.atribut = atribut;
        this.bobot = bobot;
    }

    // Getters and setters
    public String getIdKriteria() {
        return idKriteria;
    }

    public void setIdKriteria(String idKriteria) {
        this.idKriteria = idKriteria;
    }

    public String getNamaKriteria() {
        return namaKriteria;
    }

    public void setNamaKriteria(String namaKriteria) {
        this.namaKriteria = namaKriteria;
    }

    public String getAtribut() {
        return atribut;
    }

    public void setAtribut(String atribut) {
        this.atribut = atribut;
    }

    public double getBobot() {
        return bobot;
    }

    public void setBobot(double bobot) {
        this.bobot = bobot;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return namaKriteria + " (Bobot: " + bobot + "%)";
    }
}

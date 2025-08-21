package com.produk.saw.model;

import java.time.LocalDateTime;

/**
 * Model class for NilaiStandarSaw entity
 */
public class NilaiStandarSaw {
    private int idNilai;
    private String keterangan;
    private String singkatan;
    private int nilai;
    private int createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public NilaiStandarSaw() {
    }

    public NilaiStandarSaw(int idNilai, String keterangan, String singkatan, int nilai) {
        this.idNilai = idNilai;
        this.keterangan = keterangan;
        this.singkatan = singkatan;
        this.nilai = nilai;
    }

    // Getters and setters
    public int getIdNilai() {
        return idNilai;
    }

    public void setIdNilai(int idNilai) {
        this.idNilai = idNilai;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getSingkatan() {
        return singkatan;
    }

    public void setSingkatan(String singkatan) {
        this.singkatan = singkatan;
    }

    public int getNilai() {
        return nilai;
    }

    public void setNilai(int nilai) {
        this.nilai = nilai;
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
        return keterangan + " (" + singkatan + ") - " + nilai;
    }
}

package com.produk.saw.model;

import java.time.LocalDateTime;

/**
 * Model class for NilaiProduk entity
 */
public class NilaiProduk {
    private int idNilaiProduk;
    private String idProduk;
    private String idKriteria;
    private int idNilaiStandar;
    private int createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for joined data
    private String namaProduk;
    private String namaKriteria;
    private int nilai;
    private String keterangan;
    private String singkatan;

    public NilaiProduk() {
    }

    public NilaiProduk(int idNilaiProduk, String idProduk, String idKriteria, int idNilaiStandar) {
        this.idNilaiProduk = idNilaiProduk;
        this.idProduk = idProduk;
        this.idKriteria = idKriteria;
        this.idNilaiStandar = idNilaiStandar;
    }

    // Getters and setters
    public int getIdNilaiProduk() {
        return idNilaiProduk;
    }

    public void setIdNilaiProduk(int idNilaiProduk) {
        this.idNilaiProduk = idNilaiProduk;
    }

    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public String getIdKriteria() {
        return idKriteria;
    }

    public void setIdKriteria(String idKriteria) {
        this.idKriteria = idKriteria;
    }

    public int getIdNilaiStandar() {
        return idNilaiStandar;
    }

    public void setIdNilaiStandar(int idNilaiStandar) {
        this.idNilaiStandar = idNilaiStandar;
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

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getNamaKriteria() {
        return namaKriteria;
    }

    public void setNamaKriteria(String namaKriteria) {
        this.namaKriteria = namaKriteria;
    }

    public int getNilai() {
        return nilai;
    }

    public void setNilai(int nilai) {
        this.nilai = nilai;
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
}

package com.produk.saw.model;

import java.time.LocalDateTime;

/**
 * Model class for Produk entity
 */
public class Produk {
    private String idProduk;
    private String namaProduk;
    private String kategoriProduk;
    private String deskripsi;
    private int createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private double nilaiAkhir; // untuk hasil perhitungan SAW
    private int peringkat; // untuk hasil perhitungan SAW

    public Produk() {
    }

    public Produk(String idProduk, String namaProduk, String kategoriProduk) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.kategoriProduk = kategoriProduk;
    }

    // Getters and setters
    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getKategoriProduk() {
        return kategoriProduk;
    }

    public void setKategoriProduk(String kategoriProduk) {
        this.kategoriProduk = kategoriProduk;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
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
    
    public double getNilaiAkhir() {
        return nilaiAkhir;
    }
    
    public void setNilaiAkhir(double nilaiAkhir) {
        this.nilaiAkhir = nilaiAkhir;
    }
    
    public int getPeringkat() {
        return peringkat;
    }
    
    public void setPeringkat(int peringkat) {
        this.peringkat = peringkat;
    }
    
    @Override
    public String toString() {
        return idProduk + " - " + namaProduk;
    }
}

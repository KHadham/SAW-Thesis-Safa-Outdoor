package com.produk.saw.model;

import java.time.LocalDateTime;

/**
 * Model class for HasilSaw entity
 */
public class HasilSaw {
    private int idHasil;
    private String idProduk;
    private double nilaiAkhir;
    private int peringkat;
    private int calculatedBy;
    private LocalDateTime createdAt;
    
    // Additional fields for joined data
    private String namaProduk;

    public HasilSaw() {
    }

    public HasilSaw(String idProduk, double nilaiAkhir, int peringkat, int calculatedBy) {
        this.idProduk = idProduk;
        this.nilaiAkhir = nilaiAkhir;
        this.peringkat = peringkat;
        this.calculatedBy = calculatedBy;
    }

    // Getters and setters
    public int getIdHasil() {
        return idHasil;
    }

    public void setIdHasil(int idHasil) {
        this.idHasil = idHasil;
    }

    public String getIdProduk() {
        return idProduk;
    }

    public void setIdProduk(String idProduk) {
        this.idProduk = idProduk;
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

    public int getCalculatedBy() {
        return calculatedBy;
    }

    public void setCalculatedBy(int calculatedBy) {
        this.calculatedBy = calculatedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }
}

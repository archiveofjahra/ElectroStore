package com.mycompany.electrostore.model;

import java.io.Serializable;

public abstract class Produk implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nama;
    private String merk;
    private double harga;

    public static int totalProdukBerhasilDibuat = 0;

    public Produk(String nama, String merk, double harga) throws Exception {
        if (harga <= 0) {
            throw new Exception("Harga produk tidak valid! Harus lebih besar dari 0.");
        }
        this.nama = nama;
        this.merk = merk;
        this.harga = harga;
        totalProdukBerhasilDibuat++;
    }

    public String getNama() {
        return this.nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getMerk() {
        return this.merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public double getHarga() {
        return this.harga;
    }

    public void setHarga(double harga) throws Exception {
        if (harga <= 0) {
            throw new Exception("Harga tidak boleh nol atau negatif!");
        }
        this.harga = harga;
    }

    public void tampilkanInfo() {
        System.out.printf("Nama: %-18s | Merk: %-10s | Harga: Rp%.0f", this.nama, this.merk, this.harga);
    }

    public String getInfoTeks() {
        return String.format("Nama: %-18s | Merk: %-10s | Harga: Rp%.0f", this.nama, this.merk, this.harga);
    }

    public abstract void garansi();
}
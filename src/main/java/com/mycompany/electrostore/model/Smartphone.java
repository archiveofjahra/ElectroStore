package com.mycompany.electrostore.model;

import com.mycompany.electrostore.model.DapatDipinjam;

public class Smartphone extends Produk implements DapatDipinjam {
    private int kapasitasBaterai;

    public Smartphone(String nama, String merk, double harga, int kapasitasBaterai) throws Exception {
        super(nama, merk, harga);
        if (kapasitasBaterai <= 0) {
            throw new Exception("Kapasitas baterai tidak valid! Harus lebih dari 0 mAh.");
        }
        this.kapasitasBaterai = kapasitasBaterai;
    }

    public int getKapasitasBaterai() {
        return this.kapasitasBaterai;
    }

    public void setKapasitasBaterai(int kapasitasBaterai) throws Exception {
        if (kapasitasBaterai <= 0) {
            throw new Exception("Kapasitas baterai tidak valid!");
        }
        this.kapasitasBaterai = kapasitasBaterai;
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Smartphone] Nama: %-18s | Merk: %-10s | Harga: Rp%-10.0f | Baterai: %d mAh%n",
                getNama(), getMerk(), getHarga(), this.kapasitasBaterai);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Smartphone] Nama: %-18s | Merk: %-10s | Harga: Rp%-10.0f | Baterai: %d mAh",
                getNama(), getMerk(), getHarga(), this.kapasitasBaterai);
    }

    @Override
    public void garansi() {
        System.out.println("   -> Info Garansi: Garansi Resmi Smartphone 1 Tahun.");
    }

    @Override
    public void prosesSewaFisik() {
        System.out.println("   -> [PROSES SEWA] Smartphone disiapkan dengan tempered glass & kabel data.");
    }
}
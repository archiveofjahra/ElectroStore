package com.mycompany.electrostore.model;

import com.mycompany.electrostore.model.DapatDipinjam;
import com.mycompany.electrostore.model.DapatDinilai;

public class Laptop extends Produk implements DapatDipinjam, DapatDinilai {
    private int ramGB;

    public Laptop(String nama, String merk, double harga, int ramGB) throws Exception {
        super(nama, merk, harga);
        if (ramGB <= 0) {
            throw new Exception("Kapasitas RAM harus lebih besar dari 0 GB!");
        }
        this.ramGB = ramGB;
    }

    public int getRamGB() {
        return this.ramGB;
    }

    public void setRamGB(int ramGB) throws Exception {
        if (ramGB <= 0) {
            throw new Exception("Kapasitas RAM tidak valid!");
        }
        this.ramGB = ramGB;
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Laptop]     Nama: %-18s | Merk: %-10s | Harga: Rp%-10.0f | RAM: %d GB%n",
                getNama(), getMerk(), getHarga(), this.ramGB);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Laptop]     Nama: %-18s | Merk: %-10s | Harga: Rp%-10.0f | RAM: %d GB",
                getNama(), getMerk(), getHarga(), this.ramGB);
    }

    @Override
    public void garansi() {
        System.out.println("   -> Info Garansi: Garansi Resmi Laptop 2 Tahun.");
    }

    @Override
    public void prosesSewaFisik() {
        System.out.println("   -> [PROSES SEWA] Laptop disiapkan lengkap dengan charger & tas resmi.");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("   -> [RATING ULASAN] Laptop ini mendapat nilai " + bintang + "/5 Bintang dari pengguna.");
    }
}
package com.mycompany.electrostore.model;

import com.mycompany.electrostore.model.Produk;
import com.mycompany.electrostore.model.DapatDipinjam;
import com.mycompany.electrostore.model.DapatDinilai;
import java.io.Serializable;

public class RuangServis implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaTeknisi;

    public RuangServis(String namaTeknisi) {
        this.namaTeknisi = namaTeknisi;
    }

    public void prosesPengujian(Produk item) {
        System.out.println("\n==================================================");
        System.out.println("   [AREA RUANG SERVIS & PENGUJIAN PERANGKAT]      ");
        System.out.println("   Teknisi Penanggung Jawab: " + this.namaTeknisi);
        System.out.println("==================================================");
        System.out.println("Memeriksa Produk: " + item.getNama());

        item.garansi();

        if (item instanceof DapatDipinjam) {
            DapatDipinjam itemSewa = (DapatDipinjam) item;
            itemSewa.prosesSewaFisik();
        }

        if (item instanceof DapatDinilai) {
            DapatDinilai itemRating = (DapatDinilai) item;
            itemRating.beriRating(5);
        }
        System.out.println("--------------------------------------------------");
        System.out.println("Status: Pengujian di Ruang Servis Selesai!");
    }
}
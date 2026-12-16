package com.mycompany.electrostore;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;

public class TransaksiSewa implements Serializable {
    private static final long serialVersionUID = 1L;
    private Member member;
    private Produk produk;
    private int durasiHari;

    public TransaksiSewa(Member member, Produk produk, int durasiHari) throws Exception {
        if (durasiHari <= 0) {
            throw new Exception("Durasi sewa minimal 1 hari!");
        }
        if (durasiHari > 14) {
            throw new Exception("Durasi sewa maksimal 14 hari!");
        }
        this.member = member;
        this.produk = produk;
        this.durasiHari = durasiHari;

        catatLogKeFile();
    }

    private void catatLogKeFile() {
        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true);
            String log = "Penyewa: " + member.getNama() + " (" + member.getIdMember() + ") | Perangkat: " + produk.getNama() + " | Durasi: " + durasiHari + " Hari\n";
            pipaTulis.write(log);
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }

    public void catatLogKeFile(String namaFile) {
        try (FileWriter pipaTulis = new FileWriter(namaFile, true)) {
            String log = "Penyewa: " + member.getNama() + " (" + member.getIdMember() + ") | Perangkat: " + produk.getNama() + " | Durasi: " + durasiHari + " Hari\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }

    public void tampilkanDetailTransaksi() {
        System.out.printf("Penyewa: %-15s (%s) | Perangkat: %-15s | Durasi: %d Hari%n",
                member.getNama(), member.getIdMember(), produk.getNama(), durasiHari);
    }
}

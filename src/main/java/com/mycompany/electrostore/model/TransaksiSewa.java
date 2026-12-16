package com.mycompany.electrostore.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiSewa {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";
    private Member penyewa;
    private Produk produk;
    private int durasiHari;
    private double totalBiaya;

    public TransaksiSewa(Member penyewa, Produk produk, int durasiHari) throws Exception {
        if (penyewa == null || produk == null) {
            throw new IllegalArgumentException("Data penyewa dan produk tidak boleh kosong.");
        }
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi sewa minimal 1 hari.");
        }
        this.penyewa = penyewa;
        this.produk = produk;
        this.durasiHari = durasiHari;
        this.totalBiaya = (produk.getHarga() * 0.02) * durasiHari;
    }

    public void catatLogKeFile(String pathLog) throws IOException {
        try (FileWriter fw = new FileWriter(pathLog, true)) {
            String baris = "[" + LocalDate.now() + "] Penyewa: " + penyewa.getNama()
                    + " (" + penyewa.getIdMember() + ") | Perangkat: " + produk.getNama()
                    + " | Durasi: " + durasiHari + " Hari | Total: Rp" + String.format("%.0f", totalBiaya) + "\n";
            fw.write(baris);
        }
    }
}

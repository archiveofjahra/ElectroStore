package com.mycompany.electrostore;

public class TransaksiSewa {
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
    }

    public void tampilkanDetailTransaksi() {
        System.out.printf("Penyewa: %-15s (%s) | Perangkat: %-15s | Durasi: %d Hari%n",
                member.getNama(), member.getIdMember(), produk.getNama(), durasiHari);
    }
}
package com.mycompany.electrostore.test;

import com.mycompany.electrostore.model.*;
import java.io.File;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST ELECTROSTORE ===");

        try {
            Laptop l = new Laptop("ThinkPad X1", "Lenovo", 15000000, 16);
            assert "ThinkPad X1".equals(l.getNama()) : "Nama produk tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek Laptop valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        try {
            ElectroStoreModel m = new ElectroStoreModel("Uji Harga", "t1.dat", "t1.txt");
            m.tambahProduk(new Laptop("Laptop Murah", "Asus", 50000, 8));
            System.out.println("[FAIL] TC-02: Seharusnya menolak harga di bawah Rp100.000.");
        } catch (Throwable e) {
            System.out.println("[PASS] TC-02: Validasi harga minimal berhasil -> " + e.getMessage());
        }

        try {
            ElectroStoreModel m = new ElectroStoreModel("Uji Enkapsulasi", "t2.dat", "t2.txt");
            m.tambahProduk(new Smartphone("Galaxy S24", "Samsung", 14000000, 4000));
            assert m.getJumlahProduk() == 1 : "Jumlah produk seharusnya 1";
            List<Produk> readOnly = m.getDaftarProduk();
            readOnly.clear();
            System.out.println("[FAIL] TC-03: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-03: Enkapsulasi unmodifiableList & getJumlahProduk valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-03: " + e.getMessage());
        }

        try {
            ElectroStoreModel m = new ElectroStoreModel("Uji Member", "t3.dat", "t3.txt");
            m.tambahMember(new Member("MBR-01", "Vidia Zahra Atikah", "081234567890"));
            m.tambahMember(new Member("MBR-01", "Duplikat", "081234567899"));
            System.out.println("[FAIL] TC-04: Seharusnya menolak duplikasi ID Member.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-04: Duplikasi ID Member ditolak di Model.");
        }

        String dbUji = "test_electrostore.dat";
        String logUji = "test_log_electrostore.txt";
        try {
            ElectroStoreModel mSimpan = new ElectroStoreModel("Uji I/O", dbUji, logUji);
            mSimpan.tambahProduk(new Tablet("iPad Pro", "Apple", 16000000, 11.0));
            mSimpan.tambahMember(new Member("MBR-02", "Akbar Rido Novanda", "085712345678"));
            mSimpan.prosesSewa("MBR-02", "iPad Pro", 3);
            mSimpan.simpanDataKeFile();

            ElectroStoreModel mMuat = new ElectroStoreModel("Uji I/O", dbUji, logUji);
            mMuat.muatDataDariFile();
            assert mMuat.cariProdukByNama("iPad Pro") != null : "Produk gagal dimuat";
            assert mMuat.getJumlahMember() == 1 : "Member gagal dimuat";
            assert mMuat.bacaLogTransaksiTeks().contains("MBR-02") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-05: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        } finally {
            new File(dbUji).delete();
            new File(logUji).delete();
        }
    }
}

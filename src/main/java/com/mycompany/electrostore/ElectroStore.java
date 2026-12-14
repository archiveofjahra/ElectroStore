package com.mycompany.electrostore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ElectroStore {

    public static void cariProduk(String nama, ArrayList<Produk> daftar) throws ProdukTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Nama: '" + nama + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;
        for (Produk p : daftar) {
            if (p.getNama().equalsIgnoreCase(nama)) {
                System.out.print(">> ");
                p.tampilkanInfo();
                simulasiProsesLayanan(p);
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new ProdukTidakDitemukanException("Perangkat dengan nama '" + nama + "' tidak ditemukan!");
        }
    }

    public static void cariProduk(String merk, boolean isMerk, ArrayList<Produk> daftar) throws ProdukTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Merk: '" + merk + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;
        for (Produk p : daftar) {
            if (p.getMerk().equalsIgnoreCase(merk)) {
                System.out.print(">> ");
                p.tampilkanInfo();
                simulasiProsesLayanan(p);
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new ProdukTidakDitemukanException("Perangkat dengan merk '" + merk + "' tidak ditemukan!");
        }
    }

    public static void cariProduk(double hargaMaksimal, ArrayList<Produk> daftar) throws ProdukTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.printf(" Hasil Pencarian Produk <= Rp%.0f%n", hargaMaksimal);
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;
        for (Produk p : daftar) {
            if (p.getHarga() <= hargaMaksimal) {
                System.out.print(">> ");
                p.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new ProdukTidakDitemukanException("Tidak ada perangkat di bawah batas harga Rp" + (long) hargaMaksimal);
        }
    }

    public static void simulasiProsesLayanan(Produk item) {
        item.garansi();

        if (item instanceof DapatDipinjam) {
            DapatDipinjam itemSewa = (DapatDipinjam) item;
            itemSewa.prosesSewaFisik();
        }

        if (item instanceof DapatDinilai) {
            DapatDinilai itemRating = (DapatDinilai) item;
            itemRating.beriRating(5);
        }
    }

    public static void simpanDataKeFile(ArrayList<Produk> daftarProduk, HashMap<String, Member> dataMember, ArrayList<TransaksiSewa> daftarTransaksi) {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_electrostore.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(daftarProduk);
            mesinPembeku.writeObject(dataMember);
            mesinPembeku.writeObject(daftarTransaksi);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    public static void bacaLogTransaksi() {
        System.out.println("\n>>> RIWAYAT LOG TRANSAKSI (FILE I/O TEKS) <<<");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("[-] Belum ada log transaksi di file log_transaksi.txt.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("[-] Gagal membuka file log.");
        }
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ArrayList<Produk> daftarProduk = new ArrayList<>();
        HashMap<String, Member> dataMember = new HashMap<>();
        ArrayList<TransaksiSewa> daftarTransaksi = new ArrayList<>();

        RuangServis ruangServisToko = new RuangServis("Rae (Teknisi Utama)");

        boolean berhasilMuat = false;
        try {
            File cekFile = new File("data_electrostore.dat");
            if (cekFile.exists()) {
                FileInputStream fileMasuk = new FileInputStream(cekFile);
                ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

                daftarProduk = (ArrayList<Produk>) mesinPembangkit.readObject();
                dataMember = (HashMap<String, Member>) mesinPembangkit.readObject();
                daftarTransaksi = (ArrayList<TransaksiSewa>) mesinPembangkit.readObject();

                Produk.totalProdukBerhasilDibuat = daftarProduk.size();
                mesinPembangkit.close();
                berhasilMuat = true;
                System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan (Deserialization).");
            }
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }

        if (!berhasilMuat) {
            try {
                daftarProduk.add(new Laptop("ThinkPad L14", "Lenovo", 12500000, 16));
                daftarProduk.add(new Laptop("ProBook 630 G8", "HP", 11000000, 8));
                daftarProduk.add(new Smartphone("Galaxy S23", "Samsung", 13000000, 3900));
                daftarProduk.add(new Smartphone("Redmi Note 12", "Xiaomi", 2500000, 5000));
                daftarProduk.add(new Tablet("iPad Air 5", "Apple", 10500000, 10.9));
                daftarProduk.add(new Smartwatch("Galaxy Watch 5", "Samsung", 3800000, true));

                dataMember.put("MBR001", new Member("MBR001", "Rae Atikah"));
                dataMember.put("MBR002", new Member("MBR002", "Devi Muliyanti"));
                dataMember.put("MBR003", new Member("MBR003", "Aisah"));
            } catch (Exception e) {
                System.out.println("Inisialisasi data awal gagal: " + e.getMessage());
            }
        }

        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n==================================================");
            System.out.println("   ELECTROSTORE ADVANCED INVENTORY SYSTEM (MODUL 11)");
            System.out.println("==================================================");
            System.out.println(" [1] Tambah Produk Baru (ArrayList)");
            System.out.println(" [2] Daftar Seluruh Perangkat & Layanan");
            System.out.println(" [3] Masuk Ke Ruang Servis (Uji Perangkat)");
            System.out.println(" [4] Cari Produk (Demo Custom Exception)");
            System.out.println(" [5] Filter Kategori Perangkat Produk");
            System.out.println(" [6] Pembaruan Harga");
            System.out.println(" [7] Transaksi Sewa / Peminjaman Perangkat");
            System.out.println(" [8] Kelola Data Member Toko (Demo HashMap)");
            System.out.println(" [9] Laporan Aset & Riwayat Transaksi");
            System.out.println(" [10] Baca File Log Transaksi (File I/O Teks)");
            System.out.println(" [11] Simpan & Keluar (Serialization)");
            System.out.println("==================================================");
            System.out.print("Pilih Menu Opsi (1-11): ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n>>> FORM TAMBAH PRODUK BARU <<<");
                        System.out.println("1. Tambah Laptop");
                        System.out.println("2. Tambah Smartphone");
                        System.out.println("3. Tambah Tablet");
                        System.out.println("4. Tambah Smartwatch");
                        System.out.print("Pilih Jenis Perangkat (1-4): ");
                        int jenis = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Nama Produk  : ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Merk Produk  : ");
                        String merk = scanner.nextLine();
                        System.out.print("Masukkan Harga (Rp)   : ");
                        double harga = scanner.nextDouble();
                        scanner.nextLine();

                        if (jenis == 1) {
                            System.out.print("Kapasitas RAM (GB)    : ");
                            int ram = scanner.nextInt();
                            scanner.nextLine();
                            daftarProduk.add(new Laptop(nama, merk, harga, ram));
                        } else if (jenis == 2) {
                            System.out.print("Kapasitas Baterai(mAh): ");
                            int baterai = scanner.nextInt();
                            scanner.nextLine();
                            daftarProduk.add(new Smartphone(nama, merk, harga, baterai));
                        } else if (jenis == 3) {
                            System.out.print("Ukuran Layar (Inci)   : ");
                            double layar = scanner.nextDouble();
                            scanner.nextLine();
                            daftarProduk.add(new Tablet(nama, merk, harga, layar));
                        } else if (jenis == 4) {
                            System.out.print("Tahan Air (true/false): ");
                            boolean tahanAir = scanner.nextBoolean();
                            scanner.nextLine();
                            daftarProduk.add(new Smartwatch(nama, merk, harga, tahanAir));
                        } else {
                            System.out.println("[-] Pilihan tidak valid!");
                            break;
                        }
                        System.out.println("[+] SUKSES: Perangkat berhasil ditambahkan. Total: " + daftarProduk.size());
                    }

                    case 2 -> {
                        System.out.println("\n>>> DAFTAR INVENTARIS & SIMULASI POLIMORFISME <<<");
                        if (daftarProduk.isEmpty()) {
                            System.out.println("[-] Belum ada perangkat tersimpan.");
                        } else {
                            for (int i = 0; i < daftarProduk.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarProduk.get(i).tampilkanInfo();
                                simulasiProsesLayanan(daftarProduk.get(i));
                                System.out.println();
                            }
                            System.out.println("--------------------------------------------------");
                            System.out.println("* Total Perangkat Berhasil Dibuat: " + Produk.totalProdukBerhasilDibuat);
                            System.out.println("* Total Perangkat Tersimpan di ArrayList: " + daftarProduk.size());
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 3 -> {
                        System.out.println("\n>>> LAYANAN RUANG SERVIS & UJI PERANGKAT <<<");
                        if (daftarProduk.isEmpty()) {
                            System.out.println("[-] Tidak ada produk untuk diuji di Ruang Servis.");
                        } else {
                            System.out.println("Pilih produk yang akan dibawa ke Ruang Servis:");
                            for (int i = 0; i < daftarProduk.size(); i++) {
                                System.out.println((i + 1) + ". " + daftarProduk.get(i).getNama());
                            }
                            System.out.print("Pilih Nomor Produk: ");
                            int noProduk = scanner.nextInt();
                            scanner.nextLine();

                            if (noProduk > 0 && noProduk <= daftarProduk.size()) {
                                ruangServisToko.prosesPengujian(daftarProduk.get(noProduk - 1));
                            } else {
                                System.out.println("[-] Pilihan nomor produk tidak ada.");
                            }
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 4 -> {
                        System.out.println("\n>>> FITUR PENCARIAN PRODUK (DEMO CUSTOM EXCEPTION) <<<");
                        System.out.println("1. Cari Berdasarkan Nama");
                        System.out.println("2. Cari Berdasarkan Merk");
                        System.out.println("3. Cari Berdasarkan Batas Harga Maksimal");
                        System.out.print("Pilih Metode Cari (1-3): ");
                        int modeCari = scanner.nextInt();
                        scanner.nextLine();

                        try {
                            if (modeCari == 1) {
                                System.out.print("Masukkan Nama Produk: ");
                                String namaCari = scanner.nextLine();
                                cariProduk(namaCari, daftarProduk);
                            } else if (modeCari == 2) {
                                System.out.print("Masukkan Merk Produk: ");
                                String merkCari = scanner.nextLine();
                                cariProduk(merkCari, true, daftarProduk);
                            } else if (modeCari == 3) {
                                System.out.print("Masukkan Batas Harga Maksimal (Rp): ");
                                double maxHarga = scanner.nextDouble();
                                scanner.nextLine();
                                cariProduk(maxHarga, daftarProduk);
                            } else {
                                System.out.println("[-] Pilihan tidak valid.");
                            }
                        } catch (ProdukTidakDitemukanException e) {
                            System.out.println("[Peringatan Exception] " + e.getMessage());
                        } finally {
                            System.out.println("-> [FINALLY] Sesi pencarian produk selesai dieksekusi.");
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 5 -> {
                        System.out.println("\n>>> FILTER KATEGORI <<<");
                        System.out.println("1. Khusus Laptop");
                        System.out.println("2. Khusus Smartphone");
                        System.out.println("3. Khusus Tablet");
                        System.out.println("4. Khusus Smartwatch");
                        System.out.print("Pilih Filter (1-4): ");
                        int filter = scanner.nextInt();
                        scanner.nextLine();

                        System.out.println("\n--- Hasil Filter ---");
                        boolean ada = false;
                        for (Produk p : daftarProduk) {
                            if (filter == 1 && p instanceof Laptop) {
                                p.tampilkanInfo();
                                ada = true;
                            } else if (filter == 2 && p instanceof Smartphone) {
                                p.tampilkanInfo();
                                ada = true;
                            } else if (filter == 3 && p instanceof Tablet) {
                                p.tampilkanInfo();
                                ada = true;
                            } else if (filter == 4 && p instanceof Smartwatch) {
                                p.tampilkanInfo();
                                ada = true;
                            }
                        }
                        if (!ada) System.out.println("[-] Perangkat dalam kategori ini tidak ditemukan.");
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 6 -> {
                        System.out.println("\n>>> EDIT HARGA PRODUK <<<");
                        if (daftarProduk.isEmpty()) {
                            System.out.println("[-] Tidak ada produk untuk diedit.");
                        } else {
                            for (int i = 0; i < daftarProduk.size(); i++) {
                                System.out.printf("%d. %-18s - Rp%.0f%n", (i + 1), daftarProduk.get(i).getNama(), daftarProduk.get(i).getHarga());
                            }
                            System.out.print("Pilih nomor produk: ");
                            int noProduk = scanner.nextInt();
                            scanner.nextLine();

                            if (noProduk > 0 && noProduk <= daftarProduk.size()) {
                                System.out.print("Masukkan Harga Baru (Rp): ");
                                double hargaBaru = scanner.nextDouble();
                                scanner.nextLine();

                                daftarProduk.get(noProduk - 1).setHarga(hargaBaru);
                                System.out.println("[+] SUKSES: Harga berhasil diperbarui.");
                            } else {
                                System.out.println("[-] Nomor produk tidak ditemukan!");
                            }
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 7 -> {
                        System.out.println("\n>>> FITUR TRANSAKSI SEWA PERANGKAT <<<");
                        System.out.print("Masukkan ID Member (misal: MBR001): ");
                        String idMember = scanner.nextLine();

                        if (!dataMember.containsKey(idMember)) {
                            System.out.println("[-] Error: ID Member tidak terdaftar!");
                            break;
                        }

                        System.out.print("Masukkan Nama Perangkat yang Ingin Disewa: ");
                        String namaSewa = scanner.nextLine();

                        Produk produkSewa = null;
                        for (Produk p : daftarProduk) {
                            if (p.getNama().equalsIgnoreCase(namaSewa)) {
                                produkSewa = p;
                                break;
                            }
                        }

                        if (produkSewa == null) {
                            System.out.println("[-] Error: Perangkat tidak ditemukan!");
                        } else if (!(produkSewa instanceof DapatDipinjam)) {
                            System.out.println("[-] Error: Perangkat " + produkSewa.getNama() + " tidak dapat disewa.");
                        } else {
                            System.out.print("Masukkan Durasi Sewa (Hari): ");
                            int durasi = scanner.nextInt();
                            scanner.nextLine();

                            Member m = dataMember.get(idMember);
                            TransaksiSewa transaksi = new TransaksiSewa(m, produkSewa, durasi);
                            daftarTransaksi.add(transaksi);

                            System.out.println("[+] SUKSES BERHASIL SEWA!");
                            System.out.print("   -> ");
                            transaksi.tampilkanDetailTransaksi();
                            ((DapatDipinjam) produkSewa).prosesSewaFisik();
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 8 -> {
                        System.out.println("\n>>> KELOLA DATA MEMBER TOKO (HASHMAP) <<<");
                        System.out.println("1. Tambah Member Baru");
                        System.out.println("2. Cari Member via ID");
                        System.out.println("3. Tampilkan Semua Member");
                        System.out.print("Pilih Opsi (1-3): ");
                        int subMenu = scanner.nextInt();
                        scanner.nextLine();

                        if (subMenu == 1) {
                            System.out.print("Masukkan ID Member  : ");
                            String id = scanner.nextLine();
                            System.out.print("Masukkan Nama Member: ");
                            String namaMember = scanner.nextLine();

                            dataMember.put(id, new Member(id, namaMember));
                            System.out.println("[+] SUKSES: Member berhasil ditambahkan.");
                        } else if (subMenu == 2) {
                            System.out.print("Masukkan ID Member yang dicari: ");
                            String idCari = scanner.nextLine();

                            if (dataMember.containsKey(idCari)) {
                                System.out.print("[+] DITEMUKAN! ");
                                dataMember.get(idCari).tampilkanInfo();
                            } else {
                                System.out.println("[-] Member dengan ID tersebut tidak terdaftar.");
                            }
                        } else if (subMenu == 3) {
                            System.out.println("\n--- DAFTAR SELURUH MEMBER TOKO ---");
                            System.out.println("Total Member Terdaftar: " + dataMember.size());
                            for (String keyId : dataMember.keySet()) {
                                dataMember.get(keyId).tampilkanInfo();
                            }
                        } else {
                            System.out.println("[-] Opsi sub-menu member tidak valid.");
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 9 -> {
                        System.out.println("\n>>> LAPORAN ANALISIS ASET & RIWAYAT TRANSAKSI <<<");
                        if (daftarProduk.isEmpty()) {
                            System.out.println("[-] Tidak ada data aset.");
                        } else {
                            double totalAset = 0;
                            Produk termahal = daftarProduk.get(0);
                            Produk termurah = daftarProduk.get(0);

                            for (Produk p : daftarProduk) {
                                double harga = p.getHarga();
                                totalAset += harga;
                                if (harga > termahal.getHarga()) termahal = p;
                                if (harga < termurah.getHarga()) termurah = p;
                            }

                            System.out.println("--------------------------------------------------");
                            System.out.printf(" Total Unit Tersimpan     : %d Unit%n", daftarProduk.size());
                            System.out.printf(" Total Nilai Aset Gudang  : Rp%.0f%n", totalAset);
                            System.out.printf(" Rata-rata Harga Perangkat: Rp%.0f%n", (totalAset / daftarProduk.size()));
                            System.out.println("--------------------------------------------------");
                            System.out.printf(" [+] Produk Termahal : %s (Rp%.0f)%n", termahal.getNama(), termahal.getHarga());
                            System.out.printf(" [+] Produk Termurah : %s (Rp%.0f)%n", termurah.getNama(), termurah.getHarga());
                            System.out.println("--------------------------------------------------");
                            System.out.println(" Total Member Terdaftar  : " + dataMember.size() + " Orang");
                            System.out.println(" Total Transaksi Sewa    : " + daftarTransaksi.size() + " Transaksi");
                            System.out.println("--------------------------------------------------");
                            System.out.println(" Riwayat Transaksi Sewa Perangkat:");
                            if (daftarTransaksi.isEmpty()) {
                                System.out.println(" [-] Belum ada transaksi sewa.");
                            } else {
                                for (int i = 0; i < daftarTransaksi.size(); i++) {
                                    System.out.print(" " + (i + 1) + ". ");
                                    daftarTransaksi.get(i).tampilkanDetailTransaksi();
                                }
                            }
                            System.out.println("--------------------------------------------------");
                        }
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 10 -> {
                        bacaLogTransaksi();
                        System.out.print("\nTekan Enter untuk kembali...");
                        scanner.nextLine();
                    }

                    case 11 -> {
                        System.out.println("\nMenyimpan seluruh data ke penyimpanan permanen...");
                        simpanDataKeFile(daftarProduk, dataMember, daftarTransaksi);
                        System.out.println("==================================================");
                        System.out.println(" TERIMA KASIH TELAH MENGGUNAKAN ELECTROSTORE SYSTEM");
                        System.out.println("==================================================");
                        isRunning = false;
                    }

                    default -> System.out.println("[-] Opsi menu tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[ERROR INPUT] Format input salah! Harap masukkan ANGKA.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] Terjadi kesalahan: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
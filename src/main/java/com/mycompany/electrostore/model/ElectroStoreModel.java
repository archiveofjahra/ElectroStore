package com.mycompany.electrostore.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Mengelola koleksi perangkat {@link Produk}, data keanggotaan {@link Member},
 * aturan validasi bisnis, serta persistensi data berbasis File I/O.
 *
 * @author Vidia Zahra Atikah
 * @version 2.0
 */
public class ElectroStoreModel {

    private static final String DEFAULT_FILE_DATABASE = "data_electrostore.dat";
    private static final String DEFAULT_FILE_LOG = "log_transaksi.txt";
    private static final double HARGA_MINIMAL = 100000;
    private static final int PANJANG_MINIMAL_NAMA_TOKO = 3;

    private String namaToko;
    private final String fileDatabase;
    private final String fileLog;
    private ArrayList<Produk> daftarProduk;
    private HashMap<String, Member> daftarMember;

    public ElectroStoreModel(String namaToko) {
        this(namaToko, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public ElectroStoreModel(String namaToko, String fileDatabase, String fileLog) {
        this.namaToko = namaToko;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.daftarProduk = new ArrayList<>();
        this.daftarMember = new HashMap<>();
    }

    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < PANJANG_MINIMAL_NAMA_TOKO) {
            throw new IllegalArgumentException("Nama toko minimal " + PANJANG_MINIMAL_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }

    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    public int getJumlahMember() {
        return daftarMember.size();
    }

    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(this.daftarProduk);
    }

    public List<Member> getDaftarMember() {
        return Collections.unmodifiableList(new ArrayList<>(this.daftarMember.values()));
    }

    public Produk getProdukInt(int index) {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new IndexOutOfBoundsException("Indeks produk tidak valid.");
        }
        return daftarProduk.get(index);
    }

    public Member getMember(String idMember) {
        return daftarMember.get(idMember);
    }

    /**
     * Menambahkan perangkat baru ke inventaris setelah memvalidasi harga dan duplikasi nama.
     *
     * @param produkBaru objek {@link Produk} yang akan ditambahkan
     * @throws IllegalArgumentException jika objek null, harga di bawah batas, atau nama duplikat
     */
    public void tambahProduk(Produk produkBaru) {
        if (produkBaru == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (produkBaru.getHarga() < HARGA_MINIMAL) {
            throw new IllegalArgumentException("Harga minimal perangkat adalah Rp100.000.");
        }
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(produkBaru.getNama())) {
                throw new IllegalArgumentException("Produk '" + produkBaru.getNama() + "' sudah terdaftar!");
            }
        }
        daftarProduk.add(produkBaru);
    }

    public void ubahHargaProduk(int index, double hargaBaru) throws Exception {
        if (hargaBaru < HARGA_MINIMAL) {
            throw new IllegalArgumentException("Harga tidak boleh di bawah Rp100.000.");
        }
        Produk target = getProdukInt(index);
        target.setHarga(hargaBaru);
    }

    public void hapusProduk(int index) {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new IndexOutOfBoundsException("Indeks produk tidak valid.");
        }
        daftarProduk.remove(index);
    }

    /**
     * Mendaftarkan member baru dengan pencegahan duplikasi ID Member.
     *
     * @param memberBaru objek {@link Member} baru
     * @throws IllegalArgumentException jika ID sudah terdaftar atau format tidak valid
     */
    public void tambahMember(Member memberBaru) {
        if (memberBaru == null) {
            throw new IllegalArgumentException("Objek member tidak boleh null.");
        }
        if (daftarMember.containsKey(memberBaru.getIdMember())) {
            throw new IllegalArgumentException("ID Member " + memberBaru.getIdMember() + " sudah terdaftar!");
        }
        daftarMember.put(memberBaru.getIdMember(), memberBaru);
    }

    public void ubahNamaMember(String idMember, String namaBaru) {
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama member tidak boleh kosong!");
        }
        Member m = daftarMember.get(idMember);
        if (m == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        m.setNama(namaBaru.trim());
    }

    public Produk cariProdukByNama(String nama) throws ProdukTidakDitemukanException {
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(nama)) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Perangkat '" + nama + "' tidak ditemukan!");
    }

    /**
     * Memvalidasi dan mencatat transaksi penyewaan ke berkas log.
     *
     * @param idMember   ID member penyewa
     * @param namaProduk nama perangkat yang disewa
     * @param durasiHari lama penyewaan dalam hari
     * @throws Exception jika member/produk tidak valid atau gagal menulis log
     */
    public void prosesSewa(String idMember, String namaProduk, int durasiHari) throws Exception {
        Member penyewa = daftarMember.get(idMember);
        if (penyewa == null) {
            throw new IllegalArgumentException("Member penyewa tidak ditemukan.");
        }
        Produk produk = cariProdukByNama(namaProduk);
        TransaksiSewa trx = new TransaksiSewa(penyewa, produk, durasiHari);
        trx.catatLogKeFile(fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarProduk);
            oos.writeObject(this.daftarMember);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File file = new File(fileDatabase);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                this.daftarProduk = (ArrayList<Produk>) ois.readObject();
                this.daftarMember = (HashMap<String, Member>) ois.readObject();
                return;
            }
        }
        inisialisasiDataDefault();
    }

    public void inisialisasiDataDefault() {
        try {
            if (daftarProduk.isEmpty()) {
                daftarProduk.add(new Laptop("ThinkPad L14", "Lenovo", 12500000, 16));
                daftarProduk.add(new Smartphone("Galaxy S23", "Samsung", 13000000, 3900));
                daftarProduk.add(new Tablet("iPad Air 5", "Apple", 10500000, 10.9));
                daftarProduk.add(new Smartwatch("Galaxy Watch 5", "Samsung", 3800000, true));
            }
            if (daftarMember.isEmpty()) {
                daftarMember.put("MBR-01", new Member("MBR-01", "Vidia Zahra Atikah", "081234567890"));
                daftarMember.put("MBR-02", new Member("MBR-02", "Akbar Rido Novanda", "085712345678"));
                daftarMember.put("MBR-03", new Member("MBR-03", "Syahriandy Sai Yahya", "089612345678"));
            }
        } catch (Exception e) {
            System.out.println("Gagal inisialisasi data awal: " + e.getMessage());
        }
    }

    public String bacaLogTransaksiTeks() {
        File file = new File(fileLog);
        if (!file.exists()) {
            return "Belum ada riwayat transaksi di " + fileLog;
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                sb.append(baris).append("\n");
            }
        } catch (IOException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}

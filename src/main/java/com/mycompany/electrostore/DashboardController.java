package com.mycompany.electrostore;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String FILE_DATA = "data_electrostore.dat";
    private static final String FILE_LOG = "log_transaksi.txt";

    @FXML private RadioButton rbLaptop, rbSmartphone, rbTablet, rbSmartwatch;
    @FXML private TextField tfNamaProduk, tfHarga, tfSpek, tfCariProduk;
    @FXML private ComboBox<String> cbMerk;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkGaransi;
    @FXML private Label lblErrNama, lblErrMerk, lblErrAngka;
    @FXML private ListView<String> lvProduk;

    @FXML private TextField tfIdMember, tfNamaMember, tfNoHp;
    @FXML private Label lblErrIdMember, lblErrNamaMember, lblErrHp;
    @FXML private ListView<String> lvMember;

    @FXML private ComboBox<String> cbPenyewa, cbProdukSewa;
    @FXML private TextField tfLamaHari;
    @FXML private TextArea taLogTransaksi;

    private ArrayList<Produk> daftarProduk = new ArrayList<>();
    private HashMap<String, Member> daftarMember = new HashMap<>();

    @FXML
    public void initialize() {
        cbMerk.getItems().addAll("Lenovo", "Samsung", "Apple", "HP", "Asus", "Xiaomi");
        dpTanggalMasuk.setValue(LocalDate.now());
        muatDataSistem();
        segarkanTampilan();
        muatLogKeTextArea();
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if (sumber.getId().equals("btnSimpanProduk")) {
            simpanProdukBaru();
        } else if (sumber.getId().equals("btnResetForm")) {
            resetFormProduk();
        }
    }

    private void simpanProdukBaru() {
        resetLabelErrorProduk();
        boolean valid = true;

        String nama = tfNamaProduk.getText().trim();
        String merk = cbMerk.getValue();
        String hargaStr = tfHarga.getText().trim();
        String spekStr = tfSpek.getText().trim();
        LocalDate tgl = dpTanggalMasuk.getValue();
        String catatan = taCatatan.getText().trim();

        if (nama.isEmpty()) {
            lblErrNama.setText("Nama produk wajib diisi!");
            tfNamaProduk.setStyle("-fx-border-color: red;");
            valid = false;
        }
        if (merk == null) {
            lblErrMerk.setText("Merk perangkat wajib dipilih!");
            cbMerk.setStyle("-fx-border-color: red;");
            valid = false;
        }
        if (tgl == null) {
            DialogHelper.tampilkanPeringatan("Validasi Tanggal", "Tanggal masuk inventaris tidak boleh kosong.");
            valid = false;
        }

        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(nama)) {
                lblErrNama.setText("Produk dengan nama '" + nama + "' sudah terdaftar!");
                tfNamaProduk.setStyle("-fx-border-color: red;");
                valid = false;
                break;
            }
        }

        if (!valid) return;

        try {
            double harga = Double.parseDouble(hargaStr);
            if (harga < 100000) {
                throw new IllegalArgumentException("Harga minimal perangkat adalah Rp100.000.");
            }

            Produk produkBaru;
            if (rbLaptop.isSelected()) {
                int ram = Integer.parseInt(spekStr);
                if (ram <= 0) throw new IllegalArgumentException("Kapasitas RAM harus lebih dari 0 GB.");
                produkBaru = new Laptop(nama, merk, harga, ram);
            } else if (rbSmartphone.isSelected()) {
                int bat = Integer.parseInt(spekStr);
                if (bat <= 0) throw new IllegalArgumentException("Kapasitas baterai harus lebih dari 0 mAh.");
                produkBaru = new Smartphone(nama, merk, harga, bat);
            } else if (rbTablet.isSelected()) {
                double layar = Double.parseDouble(spekStr);
                if (layar <= 0) throw new IllegalArgumentException("Ukuran layar harus lebih dari 0 inci.");
                produkBaru = new Tablet(nama, merk, harga, layar);
            } else {
                boolean tahanAir = chkGaransi.isSelected();
                produkBaru = new Smartwatch(nama, merk, harga, tahanAir);
            }

            daftarProduk.add(produkBaru);
            segarkanTampilan();
            resetFormProduk();
            DialogHelper.tampilkanInfo("Berhasil",
                    "Produk berhasil ditambahkan!\nTanggal: " + tgl
                    + "\nGaransi: " + (chkGaransi.isSelected() ? "Resmi 12 Bulan" : "Non-Garansi")
                    + (catatan.isEmpty() ? "" : "\nCatatan: " + catatan));

        } catch (NumberFormatException e) {
            lblErrAngka.setText("Harga dan spesifikasi harus berupa angka yang valid!");
            tfHarga.setStyle("-fx-border-color: red;");
            tfSpek.setStyle("-fx-border-color: red;");
            DialogHelper.tampilkanError("Format Angka Salah", "Pastikan kolom Harga dan Spesifikasi hanya berisi angka.");
        } catch (Exception e) {
            lblErrAngka.setText(e.getMessage());
            DialogHelper.tampilkanError("Validasi Gagal", e.getMessage());
        }
    }

    @FXML
    private void handleCariKeyReleased(KeyEvent event) {
        String keyword = tfCariProduk.getText().trim().toLowerCase();
        lvProduk.getItems().clear();
        for (Produk p : daftarProduk) {
            if (p.getNama().toLowerCase().contains(keyword) || p.getMerk().toLowerCase().contains(keyword)) {
                lvProduk.getItems().add(p.getInfoTeks());
            }
        }
    }

    @FXML
    private void handleKlikListProduk(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int idx = lvProduk.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < daftarProduk.size()) {
                Produk p = daftarProduk.get(idx);
                DialogHelper.tampilkanInfo("Detail Spesifikasi Perangkat",
                        "Nama Perangkat : " + p.getNama()
                        + "\nMerk           : " + p.getMerk()
                        + "\nHarga Jual     : Rp" + String.format("%.0f", p.getHarga())
                        + "\nBiaya Sewa/Hari: Rp" + String.format("%.0f", p.getHarga() * 0.02));
            }
        }
    }

    @FXML
    private void handleUbahHargaDialog() {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Produk", "Silakan pilih produk di daftar terlebih dahulu.");
            return;
        }
        Produk terpilih = daftarProduk.get(idx);
        Optional<String> inputHarga = DialogHelper.tampilkanInputTeks(
                "Ubah Harga Produk",
                "Perbarui Harga: " + terpilih.getNama(),
                "Masukkan harga baru (Rp):",
                String.format("%.0f", terpilih.getHarga())
        );

        inputHarga.ifPresent(nilaiBaru -> {
            try {
                double hargaBaru = Double.parseDouble(nilaiBaru.trim());
                if (hargaBaru < 100000) {
                    throw new IllegalArgumentException("Harga tidak boleh di bawah Rp100.000.");
                }
                terpilih.setHarga(hargaBaru);
                segarkanTampilan();
                DialogHelper.tampilkanInfo("Sukses", "Harga " + terpilih.getNama() + " berhasil diperbarui.");
            } catch (NumberFormatException e) {
                DialogHelper.tampilkanError("Input Tidak Valid", "Harga baru harus berupa angka!");
            } catch (Exception e) {
                DialogHelper.tampilkanError("Validasi Gagal", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusProduk() {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Produk", "Pilih produk yang ingin dihapus dari daftar.");
            return;
        }
        Produk p = daftarProduk.get(idx);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus",
                "Hapus Perangkat dari Inventaris",
                "Apakah Anda yakin ingin menghapus '" + p.getNama() + "'?"
        );
        if (setuju) {
            daftarProduk.remove(idx);
            segarkanTampilan();
            DialogHelper.tampilkanInfo("Terhapus", "Produk '" + p.getNama() + "' berhasil dihapus.");
        }
    }

    @FXML
    private void handleEnterMember(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambahMember();
        }
    }

    @FXML
    private void handleTambahMember() {
        lblErrIdMember.setText("");
        lblErrNamaMember.setText("");
        lblErrHp.setText("");
        tfIdMember.setStyle("");
        tfNamaMember.setStyle("");
        tfNoHp.setStyle("");

        String id = tfIdMember.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String hp = tfNoHp.getText().trim();
        boolean valid = true;

        if (!id.matches("^MBR-\\d{2,3}$")) {
            lblErrIdMember.setText("Format ID harus MBR-XX (contoh: MBR-04).");
            tfIdMember.setStyle("-fx-border-color: red;");
            valid = false;
        } else if (daftarMember.containsKey(id)) {
            lblErrIdMember.setText("ID Member " + id + " sudah terdaftar!");
            tfIdMember.setStyle("-fx-border-color: red;");
            valid = false;
        }

        if (nama.isEmpty()) {
            lblErrNamaMember.setText("Nama lengkap wajib diisi.");
            tfNamaMember.setStyle("-fx-border-color: red;");
            valid = false;
        }

        if (!hp.matches("^08\\d{8,11}$")) {
            lblErrHp.setText("Nomor HP harus diawali 08 dan terdiri dari 10-13 digit angka.");
            tfNoHp.setStyle("-fx-border-color: red;");
            valid = false;
        }

        if (!valid) return;

        daftarMember.put(id, new Member(id, nama, hp));
        tfIdMember.clear();
        tfNamaMember.clear();
        tfNoHp.clear();
        segarkanTampilan();
        DialogHelper.tampilkanInfo("Registrasi Berhasil", "Member " + nama + " (" + id + ") berhasil didaftarkan.");
    }

    @FXML
    private void handleUbahNamaMember() {
        String terpilih = lvMember.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.tampilkanPeringatan("Pilih Member", "Klik salah satu member di daftar terlebih dahulu.");
            return;
        }

        String idMbr = terpilih.split(" - ")[0].trim();
        Member member = daftarMember.get(idMbr);

        Optional<String> namaBaru = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Member",
                "Edit Data Member: " + idMbr,
                "Masukkan nama lengkap baru:",
                member.getNama()
        );

        namaBaru.ifPresent(nama -> {
            if (nama.trim().isEmpty()) {
                DialogHelper.tampilkanError("Validasi Gagal", "Nama member tidak boleh kosong!");
            } else {
                member.setNama(nama.trim());
                segarkanTampilan();
                DialogHelper.tampilkanInfo("Berhasil", "Nama member " + idMbr + " berhasil diubah menjadi " + nama.trim());
            }
        });
    }

    @FXML
    private void handleProsesSewa() {
        try {
            String pilihanMember = cbPenyewa.getValue();
            String pilihanProduk = cbProdukSewa.getValue();
            if (pilihanMember == null || pilihanProduk == null) {
                DialogHelper.tampilkanPeringatan("Data Belum Lengkap", "Pilih member penyewa dan perangkat terlebih dahulu.");
                return;
            }

            int lamaHari = Integer.parseInt(tfLamaHari.getText().trim());

            String idMbr = pilihanMember.split(" - ")[0].trim();
            Member penyewa = daftarMember.get(idMbr);
            Produk produk = cariProdukByNama(pilihanProduk);

            Optional<String> metodeBayar = DialogHelper.tampilkanPilihan(
                    "Metode Pembayaran",
                    "Konfirmasi Pembayaran Sewa",
                    "Pilih metode pembayaran transaksi:",
                    Arrays.asList("QRIS", "Transfer Bank (BRI/BNI)", "Tunai di Toko")
            );

            if (metodeBayar.isPresent()) {
                TransaksiSewa trx = new TransaksiSewa(penyewa, produk, lamaHari);
                muatLogKeTextArea();
                tfLamaHari.clear();
                DialogHelper.tampilkanInfo("Transaksi Berhasil",
                        "Penyewaan berhasil dicatat ke " + FILE_LOG
                        + "\nMetode Bayar: " + metodeBayar.get());
            }
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanError("Format Salah", "Durasi sewa harus berupa angka bulat.");
        } catch (Exception e) {
            DialogHelper.tampilkanError("Gagal Memproses Sewa", e.getMessage());
        }
    }

    @FXML
    public void handleSimpanBiner() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_DATA))) {
            oos.writeObject(daftarProduk);
            oos.writeObject(daftarMember);
            DialogHelper.tampilkanInfo("Serialisasi Berhasil", "Seluruh data berhasil disimpan ke " + FILE_DATA);
        } catch (IOException e) {
            DialogHelper.tampilkanError("Gagal Menyimpan", "Error File I/O: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void muatDataSistem() {
        File file = new File(FILE_DATA);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                daftarProduk = (ArrayList<Produk>) ois.readObject();
                daftarMember = (HashMap<String, Member>) ois.readObject();
                return;
            } catch (Exception e) {
            }
        }
        try {
            daftarProduk.add(new Laptop("ThinkPad L14", "Lenovo", 12500000, 16));
            daftarProduk.add(new Smartphone("Galaxy S23", "Samsung", 13000000, 3900));
            daftarProduk.add(new Tablet("iPad Air 5", "Apple", 10500000, 10.9));
            daftarProduk.add(new Smartwatch("Galaxy Watch 5", "Samsung", 3800000, true));

            daftarMember.put("MBR-01", new Member("MBR-01", "Vidia Zahra Atikah", "081234567890"));
            daftarMember.put("MBR-02", new Member("MBR-02", "Akbar Rido Novanda", "085712345678"));
            daftarMember.put("MBR-03", new Member("MBR-03", "Syahriandy Sai Yahya", "089612345678"));
        } catch (Exception e) {
            System.out.println("Gagal inisialisasi data awal: " + e.getMessage());
        }
    }

    private Produk cariProdukByNama(String nama) throws ProdukTidakDitemukanException {
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(nama)) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Perangkat '" + nama + "' tidak ditemukan!");
    }

    private void segarkanTampilan() {
        lvProduk.getItems().clear();
        cbProdukSewa.getItems().clear();
        for (Produk p : daftarProduk) {
            lvProduk.getItems().add(p.getInfoTeks());
            cbProdukSewa.getItems().add(p.getNama());
        }

        lvMember.getItems().clear();
        cbPenyewa.getItems().clear();
        for (Member m : daftarMember.values()) {
            String item = m.getIdMember() + " - " + m.getNama() + " (" + m.getNoHp() + ")";
            lvMember.getItems().add(item);
            cbPenyewa.getItems().add(item);
        }
    }

    private void muatLogKeTextArea() {
        File file = new File(FILE_LOG);
        if (!file.exists()) {
            taLogTransaksi.setText("Belum ada riwayat transaksi di " + FILE_LOG);
            return;
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                sb.append(baris).append("\n");
            }
            taLogTransaksi.setText(sb.toString());
        } catch (IOException e) {
            taLogTransaksi.setText("Gagal membaca file log: " + e.getMessage());
        }
    }

    private void resetFormProduk() {
        tfNamaProduk.clear();
        cbMerk.setValue(null);
        tfHarga.clear();
        tfSpek.clear();
        taCatatan.clear();
        dpTanggalMasuk.setValue(LocalDate.now());
        chkGaransi.setSelected(true);
        rbLaptop.setSelected(true);
        resetLabelErrorProduk();
    }

    private void resetLabelErrorProduk() {
        lblErrNama.setText("");
        lblErrMerk.setText("");
        lblErrAngka.setText("");
        tfNamaProduk.setStyle("");
        cbMerk.setStyle("");
        tfHarga.setStyle("");
        tfSpek.setStyle("");
    }
}

package com.mycompany.electrostore.controller;

import com.mycompany.electrostore.model.*;
import com.mycompany.electrostore.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: red;";
    private static final String POLA_ID_MEMBER = "^MBR-\\d{2,3}$";
    private static final String POLA_NO_HP = "^08\\d{8,11}$";
    private static final List<String> DAFTAR_MERK = List.of("Lenovo", "Samsung", "Apple", "HP", "Asus", "Xiaomi");
    private static final List<String> METODE_BAYAR = Arrays.asList("QRIS", "Transfer Bank (BRI/BNI)", "Tunai di Toko");

    private ElectroStoreModel model;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulToko, lblInfoUser, lblStatusBar, lblStatistik;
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

    @FXML
    public void initialize() {
        cbMerk.getItems().addAll(DAFTAR_MERK);
        dpTanggalMasuk.setValue(LocalDate.now());
    }

    public void initData(ElectroStoreModel model, String namaPetugas, Runnable onLogout) {
        this.model = model;
        this.onLogoutCallback = onLogout;
        lblJudulToko.setText(model.getNamaToko().toUpperCase() + " — SISTEM MANAJEMEN INVENTARIS & SEWA");
        lblInfoUser.setText("Petugas: " + namaPetugas);
        segarkanTampilan();
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnSimpanProduk".equals(sumber.getId())) {
            simpanProdukBaru();
        } else if ("btnResetForm".equals(sumber.getId())) {
            resetFormProduk();
            lblStatusBar.setText("Form input produk dibersihkan.");
        }
    }

    private void simpanProdukBaru() {
        if (!validasiFormProduk()) {
            return;
        }
        try {
            Produk produkBaru = buatProdukDariForm();
            model.tambahProduk(produkBaru);

            LocalDate tgl = dpTanggalMasuk.getValue();
            String catatan = taCatatan.getText().trim();
            boolean garansi = chkGaransi.isSelected();

            segarkanTampilan();
            resetFormProduk();
            lblStatusBar.setText("Produk '" + produkBaru.getNama() + "' ditambahkan.");
            DialogHelper.tampilkanInfo("Berhasil",
                    "Produk berhasil ditambahkan!\nTanggal: " + tgl
                    + "\nGaransi: " + (garansi ? "Resmi 12 Bulan" : "Non-Garansi")
                    + (catatan.isEmpty() ? "" : "\nCatatan: " + catatan));
        } catch (NumberFormatException e) {
            lblErrAngka.setText("Harga dan spesifikasi harus berupa angka yang valid!");
            tfHarga.setStyle(STYLE_ERROR_BORDER);
            tfSpek.setStyle(STYLE_ERROR_BORDER);
            DialogHelper.tampilkanError("Format Angka Salah", "Pastikan kolom Harga dan Spesifikasi hanya berisi angka.");
        } catch (Exception e) {
            lblErrAngka.setText(e.getMessage());
            DialogHelper.tampilkanError("Validasi Gagal", e.getMessage());
        }
    }

    private boolean validasiFormProduk() {
        resetLabelErrorProduk();
        boolean valid = true;

        if (tfNamaProduk.getText().trim().isEmpty()) {
            lblErrNama.setText("Nama produk wajib diisi!");
            tfNamaProduk.setStyle(STYLE_ERROR_BORDER);
            valid = false;
        }
        if (cbMerk.getValue() == null) {
            lblErrMerk.setText("Merk perangkat wajib dipilih!");
            cbMerk.setStyle(STYLE_ERROR_BORDER);
            valid = false;
        }
        if (dpTanggalMasuk.getValue() == null) {
            DialogHelper.tampilkanPeringatan("Validasi Tanggal", "Tanggal masuk inventaris tidak boleh kosong.");
            valid = false;
        }
        return valid;
    }

    private Produk buatProdukDariForm() throws Exception {
        String nama = tfNamaProduk.getText().trim();
        String merk = cbMerk.getValue();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        String spekStr = tfSpek.getText().trim();

        if (rbLaptop.isSelected()) {
            int ram = Integer.parseInt(spekStr);
            if (ram <= 0) throw new IllegalArgumentException("Kapasitas RAM harus lebih dari 0 GB.");
            return new Laptop(nama, merk, harga, ram);
        } else if (rbSmartphone.isSelected()) {
            int bat = Integer.parseInt(spekStr);
            if (bat <= 0) throw new IllegalArgumentException("Kapasitas baterai harus lebih dari 0 mAh.");
            return new Smartphone(nama, merk, harga, bat);
        } else if (rbTablet.isSelected()) {
            double layar = Double.parseDouble(spekStr);
            if (layar <= 0) throw new IllegalArgumentException("Ukuran layar harus lebih dari 0 inci.");
            return new Tablet(nama, merk, harga, layar);
        } else {
            return new Smartwatch(nama, merk, harga, chkGaransi.isSelected());
        }
    }

    @FXML
    private void handleCariKeyReleased(KeyEvent event) {
        muatListProduk(tfCariProduk.getText());
        lblStatusBar.setText("Filter pencarian: \"" + tfCariProduk.getText() + "\"");
    }

    @FXML
    private void handleKlikListProduk(MouseEvent event) {
        if (event.getClickCount() == 2) {
            int idxList = lvProduk.getSelectionModel().getSelectedIndex();
            if (idxList >= 0 && idxList < indeksTampil.size()) {
                Produk p = model.getProdukInt(indeksTampil.get(idxList));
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
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Produk", "Silakan pilih produk di daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Produk terpilih = model.getProdukInt(idxAsli);

        Optional<String> inputHarga = DialogHelper.tampilkanInputTeks(
                "Ubah Harga Produk",
                "Perbarui Harga: " + terpilih.getNama(),
                "Masukkan harga baru (Rp):",
                String.format("%.0f", terpilih.getHarga())
        );

        inputHarga.ifPresent(nilaiBaru -> {
            try {
                double hargaBaru = Double.parseDouble(nilaiBaru.trim());
                model.ubahHargaProduk(idxAsli, hargaBaru);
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
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanPeringatan("Pilih Produk", "Pilih produk yang ingin dihapus dari daftar.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Produk p = model.getProdukInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus",
                "Hapus Perangkat dari Inventaris",
                "Apakah Anda yakin ingin menghapus '" + p.getNama() + "'?"
        );
        if (setuju) {
            model.hapusProduk(idxAsli);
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
        if (!validasiFormMember()) {
            return;
        }
        String id = tfIdMember.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String hp = tfNoHp.getText().trim();

        try {
            model.tambahMember(new Member(id, nama, hp));
            tfIdMember.clear();
            tfNamaMember.clear();
            tfNoHp.clear();
            segarkanTampilan();
            DialogHelper.tampilkanInfo("Registrasi Berhasil", "Member " + nama + " (" + id + ") berhasil didaftarkan.");
        } catch (IllegalArgumentException e) {
            lblErrIdMember.setText(e.getMessage());
            tfIdMember.setStyle(STYLE_ERROR_BORDER);
            DialogHelper.tampilkanPeringatan("Registrasi Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormMember() {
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

        if (!id.matches(POLA_ID_MEMBER)) {
            lblErrIdMember.setText("Format ID harus MBR-XX (contoh: MBR-04).");
            tfIdMember.setStyle(STYLE_ERROR_BORDER);
            valid = false;
        }
        if (nama.isEmpty()) {
            lblErrNamaMember.setText("Nama lengkap wajib diisi.");
            tfNamaMember.setStyle(STYLE_ERROR_BORDER);
            valid = false;
        }
        if (!hp.matches(POLA_NO_HP)) {
            lblErrHp.setText("Nomor HP harus diawali 08 dan terdiri dari 10-13 digit angka.");
            tfNoHp.setStyle(STYLE_ERROR_BORDER);
            valid = false;
        }
        return valid;
    }

    @FXML
    private void handleUbahNamaMember() {
        String terpilih = lvMember.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.tampilkanPeringatan("Pilih Member", "Klik salah satu member di daftar terlebih dahulu.");
            return;
        }

        String idMbr = terpilih.split(" - ")[0].trim();
        Member member = model.getMember(idMbr);

        Optional<String> namaBaru = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Member",
                "Edit Data Member: " + idMbr,
                "Masukkan nama lengkap baru:",
                member.getNama()
        );

        namaBaru.ifPresent(nama -> {
            try {
                model.ubahNamaMember(idMbr, nama);
                segarkanTampilan();
                DialogHelper.tampilkanInfo("Berhasil", "Nama member " + idMbr + " berhasil diubah menjadi " + nama.trim());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanError("Validasi Gagal", e.getMessage());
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

            Optional<String> metodeBayar = DialogHelper.tampilkanPilihan(
                    "Metode Pembayaran",
                    "Konfirmasi Pembayaran Sewa",
                    "Pilih metode pembayaran transaksi:",
                    METODE_BAYAR
            );

            if (metodeBayar.isPresent()) {
                model.prosesSewa(idMbr, pilihanProduk, lamaHari);
                taLogTransaksi.setText(model.bacaLogTransaksiTeks());
                tfLamaHari.clear();
                DialogHelper.tampilkanInfo("Transaksi Berhasil",
                        "Penyewaan berhasil dicatat ke log_transaksi.txt\nMetode Bayar: " + metodeBayar.get());
            }
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanError("Format Salah", "Durasi sewa harus berupa angka bulat.");
        } catch (Exception e) {
            DialogHelper.tampilkanError("Gagal Memproses Sewa", e.getMessage());
        }
    }

    @FXML
    public void handleSimpanBiner() {
        try {
            model.simpanDataKeFile();
            lblStatusBar.setText("Seluruh data berhasil diserialisasi ke data_electrostore.dat.");
            DialogHelper.tampilkanInfo("Serialisasi Berhasil", "Seluruh data berhasil disimpan ke data_electrostore.dat");
        } catch (IOException e) {
            DialogHelper.tampilkanError("Gagal Menyimpan", "Error File I/O: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?"
        );
        if (setuju && onLogoutCallback != null) {
            try {
                model.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanError("Peringatan Simpan Data", e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void segarkanTampilan() {
        muatListProduk(tfCariProduk.getText());

        cbProdukSewa.getItems().clear();
        for (Produk p : model.getDaftarProduk()) {
            cbProdukSewa.getItems().add(p.getNama());
        }

        lvMember.getItems().clear();
        cbPenyewa.getItems().clear();
        for (Member m : model.getDaftarMember()) {
            String item = m.getIdMember() + " - " + m.getNama() + " (" + m.getNoHp() + ")";
            lvMember.getItems().add(item);
            cbPenyewa.getItems().add(item);
        }

        taLogTransaksi.setText(model.bacaLogTransaksiTeks());
        lblStatistik.setText("Produk: " + model.getJumlahProduk() + " | Member: " + model.getJumlahMember());
    }

    private void muatListProduk(String filter) {
        lvProduk.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Produk> semua = model.getDaftarProduk();
        for (int i = 0; i < semua.size(); i++) {
            Produk p = semua.get(i);
            if (kunci.isEmpty() || p.getNama().toLowerCase().contains(kunci) || p.getMerk().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add(p.getInfoTeks());
                indeksTampil.add(i);
            }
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

package com.mycompany.electrostore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ElectroStore extends Application {

    private ArrayList<Produk> daftarProduk = new ArrayList<>();
    private HashMap<String, Member> dataMember = new HashMap<>();
    private ArrayList<TransaksiSewa> daftarTransaksi = new ArrayList<>();

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarProduk;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("ElectroStore - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    @SuppressWarnings("unchecked")
    private void muatDataDariFile() {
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
                System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan.");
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
    }

    private void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_electrostore.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(daftarProduk);
            mesinPembeku.writeObject(dataMember);
            mesinPembeku.writeObject(daftarTransaksi);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("ELECTROSTORE WAY KANAN");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanProduk();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("ElectroStore - Dashboard Inventaris Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("ELECTROSTORE - DASHBOARD GUDANG");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(215);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar produk untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Perangkat Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridProduk = new GridPane();
        gridProduk.setHgap(10);
        gridProduk.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Laptop", "Smartphone", "Tablet", "Smartwatch");
        cbJenis.setValue("Laptop");
        cbJenis.setPrefWidth(220);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: MacBook Air M2");
        tfNama.setPrefWidth(220);

        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Contoh: Apple");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 15000000");

        Label lblKhusus = new Label("Kapasitas RAM (GB):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 16");

        Button btnTambah = new Button("Tambah Produk");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridProduk.add(new Label("Jenis Perangkat:"), 0, 0);
        gridProduk.add(cbJenis, 1, 0);
        gridProduk.add(new Label("Nama Produk:"), 0, 1);
        gridProduk.add(tfNama, 1, 1);
        gridProduk.add(new Label("Merk Produk:"), 0, 2);
        gridProduk.add(tfMerk, 1, 2);
        gridProduk.add(new Label("Harga (Rp):"), 0, 3);
        gridProduk.add(tfHarga, 1, 3);
        gridProduk.add(lblKhusus, 0, 4);
        gridProduk.add(tfKhusus, 1, 4);
        gridProduk.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama atau merk produk untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Produk:"), tfCari);

        taDaftarProduk = new TextArea();
        taDaftarProduk.setEditable(false);
        taDaftarProduk.setPrefRowCount(8);
        taDaftarProduk.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarProduk, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridProduk, barCari, taDaftarProduk);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Laptop".equals(jenis)) {
                lblKhusus.setText("Kapasitas RAM (GB):");
                tfKhusus.setPromptText("Contoh: 16");
            } else if ("Smartphone".equals(jenis)) {
                lblKhusus.setText("Kapasitas Baterai (mAh):");
                tfKhusus.setPromptText("Contoh: 5000");
            } else if ("Tablet".equals(jenis)) {
                lblKhusus.setText("Ukuran Layar (Inci):");
                tfKhusus.setPromptText("Contoh: 11.0");
            } else {
                lblKhusus.setText("Tahan Air (true/false):");
                tfKhusus.setPromptText("Contoh: true");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String merk = tfMerk.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());

                if (nama.isEmpty() || merk.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Laptop".equals(jenis)) {
                    int ram = Integer.parseInt(tfKhusus.getText().trim());
                    daftarProduk.add(new Laptop(nama, merk, harga, ram));
                } else if ("Smartphone".equals(jenis)) {
                    int baterai = Integer.parseInt(tfKhusus.getText().trim());
                    daftarProduk.add(new Smartphone(nama, merk, harga, baterai));
                } else if ("Tablet".equals(jenis)) {
                    double layar = Double.parseDouble(tfKhusus.getText().trim());
                    daftarProduk.add(new Tablet(nama, merk, harga, layar));
                } else {
                    boolean tahanAir = Boolean.parseBoolean(tfKhusus.getText().trim());
                    daftarProduk.add(new Smartwatch(nama, merk, harga, tahanAir));
                }

                tfNama.clear();
                tfMerk.clear();
                tfHarga.clear();
                tfKhusus.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Sukses: Produk \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga, RAM, Baterai, atau Layar harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            simpanDataKeFile();
            lblStatusBar.setText("Data produk & member berhasil disimpan ke data_electrostore.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanProduk();
            lblStatusBar.setText("Daftar produk berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            simpanDataKeFile();
            primaryStage.setTitle("ElectroStore - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarProduk.setText(cariProdukLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan perangkat baru ke gudang.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Double-click terdeteksi: Daftar produk disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

    private String getSemuaProdukTeks() {
        if (daftarProduk.isEmpty()) {
            return "Belum ada produk yang tersimpan di gudang.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarProduk.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarProduk.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    private String cariProdukLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaProdukTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        String kunci = kataKunci.trim().toLowerCase();
        for (Produk p : daftarProduk) {
            if (p.getNama().toLowerCase().contains(kunci) || p.getMerk().toLowerCase().contains(kunci)) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada produk yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    private void perbaruiTampilanProduk() {
        taDaftarProduk.setText(getSemuaProdukTeks());
        lblStatistik.setText(
                "Toko: ElectroStore\n"
                + "Total Produk : " + daftarProduk.size() + "\n"
                + "Total Member : " + dataMember.size()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
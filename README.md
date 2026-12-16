# ElectroStore — Aplikasi Manajemen Inventaris & Sewa Perangkat Elektronik (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola inventaris perangkat elektronik (`Laptop`, `Smartphone`, `Tablet`, `Smartwatch`), data keanggotaan (`Member`), serta transaksi penyewaan dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data berbasis **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.electrostore` — Bootstrapper aplikasi (`Launcher`, `ElectroStore`) untuk inisialisasi Model dan *Dependency Injection* ke Controller.
- `com.mycompany.electrostore.model` — Entitas domain (`Produk`, `Laptop`, `Smartphone`, `Tablet`, `Smartwatch`, `Member`, `RuangServis`), interface (`DapatDinilai`, `DapatDipinjam`), exception bisnis (`ProdukTidakDitemukanException`), layanan transaksi (`TransaksiSewa`), serta pengelola data/File I/O (`ElectroStoreModel`).
- `com.mycompany.electrostore.view` — Utilitas dialog UI (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/com/mycompany/electrostore/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.electrostore.controller` — Pengendali interaksi pengguna, validasi form, dan sinkronisasi View (`LoginController`, `DashboardController`).
- `com.mycompany.electrostore.test` — Pengujian unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) 21 atau sesuai konfigurasi `pom.xml`
- JavaFX 21 (dikelola melalui Maven)
- Apache Maven / IDE (NetBeans, IntelliJ IDEA, atau VS Code)

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi JavaFX melalui `Launcher.java` atau perintah Maven:
   `mvn clean javafx:run`
2. Jalankan pengujian lapisan Model (`ModelTest.java`) untuk memverifikasi seluruh skenario unit & integrasi tanpa GUI.
